package erp.core;

import erp.core.basket.BasketItem;
import erp.core.client.Client;
import erp.core.company.Company;
import erp.core.company.InventoryItemDetails;
import erp.core.exception.InsufficientInventoryException;
import erp.core.exception.ProductNotInBasketException;
import erp.core.exception.ProductNotSuppliedByCompanyException;
import erp.core.product.Product;
import erp.core.purchase.Order;
import erp.core.purchase.Purchase;
import erp.core.purchase.PurchaseItem;
import erp.core.strategy.OrderSplitStrategy;
import erp.core.transport.NoTransport;
import erp.core.transport.OrderTransport;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * A client's shopping basket at one company: what it intends to buy, and how it
 * wants the purchase shipped.
 */
@SuppressWarnings("serial")
public class Basket implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final Client _client;
  private final Company _company;
  private final NavigableMap<Integer, BasketItem> _items;
  private final OrderSplitStrategy _defaultSplitStrategy;
  private OrderSplitStrategy _splitStrategy;
  private ShippingRate _shippingRate;
  private final List<ExtraService> _extraServices;

  /**
   * Creates an empty basket for a client at a company.
   *
   * @param client client who owns the basket
   * @param company company from which the client intends to buy
   * @param defaultSplitStrategy default order splitting strategy
   */
  public Basket(Client client, Company company, OrderSplitStrategy defaultSplitStrategy) {
    _client = client;
    _company = company;
    _items = new TreeMap<>();
    _defaultSplitStrategy = defaultSplitStrategy;
    _splitStrategy = defaultSplitStrategy;
    _shippingRate = null;
    _extraServices = new ArrayList<>();
  }

  /** @return client owning this basket */
  public Client getClient() {
    return _client;
  }

  /** @return company associated with this basket */
  public Company getCompany() {
    return _company;
  }

  /** @return {@code true} when the basket has no product lines */
  public boolean isEmpty() {
    return _items.isEmpty();
  }

  /** @return {@code true} when a transport modality has been selected */
  public boolean hasShippingRate() {
    return _shippingRate != null;
  }

  /** Checks whether the basket has at least one item and a transport modality.
   * @return {@code true} when the basket has at least one item and a transport modality */
  public boolean canCheckout() {
    return !_items.isEmpty() && _shippingRate != null;
  }

  /** Sets the order splitting strategy to use on checkout.
   * @param strategy order splitting strategy to use on checkout */
  void setSplitStrategy(OrderSplitStrategy strategy) {
    if (strategy != null) {
      _splitStrategy = strategy;
    }
  }

  /** Sets the transport modality rate to use on checkout.
   * @param rate transport modality rate to use on checkout */
  void setShippingRate(ShippingRate rate) {
    if (rate != null) {
      _shippingRate = rate;
    }
  }

  /** Appends an additional service to this basket.
   * @param service additional service to append to this basket */
  void addExtraService(ExtraService service) {
    if (service != null) {
      _extraServices.add(service);
    }
  }

  /** @return current total value of all product lines in the basket */
  public double calculateTotalPrice() {
    double total = 0.0;
    for (BasketItem item : _items.values()) {
      total += item.getLineTotal();
    }
    return total;
  }

  /**
   * Updates the quantity of a product in this basket, adding or removing lines.
   *
   * @param product product to update
   * @param amountDelta quantity delta (positive adds, negative subtracts)
   * @return resulting quantity in the basket ({@code 0} if removed)
   * @throws ProductNotSuppliedByCompanyException if the company does not supply the product
   * @throws ProductNotInBasketException if removing/zeroing a product absent from the basket
   * @throws InsufficientInventoryException if resulting quantity exceeds company stock
   */
  int updateProduct(Product product, int amountDelta)
      throws ProductNotSuppliedByCompanyException,
          ProductNotInBasketException,
          InsufficientInventoryException {
    int productId = product.getId();
    BasketItem existing = _items.get(productId);
    if (existing != null) {
      return updateExistingItem(existing, productId, amountDelta);
    }
    if (!_company.supplies(product)) {
      throw new ProductNotSuppliedByCompanyException(_company.getCompanyId(), productId);
    }
    if (amountDelta <= 0) {
      throw new ProductNotInBasketException(productId);
    }
    InventoryItemDetails supplied = _company.getInventoryDetail(product);
    if (amountDelta > supplied.getAmount()) {
      throw new InsufficientInventoryException(productId);
    }
    _items.put(productId, new BasketItem(supplied, amountDelta));
    return amountDelta;
  }

  private int updateExistingItem(BasketItem existing, int productId, int amountDelta)
      throws InsufficientInventoryException {
    int newQuantity = existing.getQuantity() + amountDelta;
    if (newQuantity <= 0) {
      _items.remove(productId);
      return 0;
    }
    if (newQuantity > existing.getSuppliedProduct().getAmount()) {
      throw new InsufficientInventoryException(productId);
    }
    existing.setQuantity(newQuantity);
    return newQuantity;
  }

  /** Removes all items and resets purchase options to their defaults. */
  void clear() {
    _items.clear();
    _shippingRate = null;
    _extraServices.clear();
    _splitStrategy = _defaultSplitStrategy;
  }

  /**
   * Validates stock and atomically converts this basket into a completed purchase.
   *
   * @param currentDate current ERP date
   * @param purchaseId identifier assigned to the new purchase
   * @return finalized purchase
   * @throws InsufficientInventoryException if any product lacks sufficient stock
   */
  Purchase checkout(int currentDate, int purchaseId)
      throws InsufficientInventoryException {
    if (!canCheckout()) {
      throw new IllegalStateException("Basket is not ready for checkout");
    }
    validateInventoryForCheckout();
    List<PurchaseItem> purchaseItems = buildFixedPriceItems();
    for (BasketItem item : _items.values()) {
      _company.decreaseStock(item.getProduct(), item.getQuantity());
    }
    OrderTransport transport = buildTransport();
    List<Order> orders = _splitStrategy.splitOrders(
        purchaseId, currentDate, purchaseItems, transport);
    Purchase purchase = new Purchase(
        purchaseId, currentDate, _client, _company, purchaseItems, orders);
    _client.addMoneySpent(purchase.calculateTotalPrice());
    _company.registerPurchase(purchase);
    clear();
    return purchase;
  }

  private void validateInventoryForCheckout() throws InsufficientInventoryException {
    for (BasketItem item : _items.values()) {
      if (item.getQuantity() > item.getSuppliedProduct().getAmount()) {
        throw new InsufficientInventoryException(item.getProduct().getId());
      }
    }
  }

  private List<PurchaseItem> buildFixedPriceItems() {
    List<PurchaseItem> items = new ArrayList<>();
    for (BasketItem item : _items.values()) {
      items.add(new PurchaseItem(item.getProduct(), item.getQuantity(), item.getUnitPrice()));
    }
    return items;
  }

  private OrderTransport buildTransport() {
    OrderTransport transport = _shippingRate == null ? new NoTransport() : _shippingRate;
    for (ExtraService service : _extraServices) {
      transport = service.decorate(transport);
    }
    return transport;
  }

  private String getTransportDescription() {
    return buildTransport().getDescription();
  }

  /** @return basket header and indented product lines in display format */
  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder()
        .append(_client.getClientsEmail())
        .append(" - ")
        .append(_company.getCompanyId())
        .append(" - ")
        .append(_splitStrategy.getName())
        .append(" - ")
        .append(getTransportDescription())
        .append(" - ")
        .append(String.format(Locale.ROOT, "%.2f", calculateTotalPrice()));
    for (BasketItem item : _items.values()) {
      sb.append("\n  ").append(item.toString());
    }
    return sb.toString();
  }
}
