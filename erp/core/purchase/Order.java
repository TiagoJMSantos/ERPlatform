package erp.core.purchase;

import erp.core.ExtraService;
import erp.core.ShippingRate;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Represents one shipment belonging to a purchase.
 */
public class Order implements Serializable, Comparable<Order> {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final int _purchaseId;
  private final int _purchaseDate;
  private final ArrayList<PurchaseItem> _purchaseItems;
  private ShippingRate _shippingRate;
  private final ArrayList<ExtraService> _extraServices;
  private boolean _delivered;

  /**
   * Creates an order belonging to a purchase.
   *
   * @param purchaseId owning purchase identifier
   * @param purchaseDate date when the purchase was made
   * @param items purchase lines included in this order
   * @param shippingRate transport modality rate applied to this order
   * @throws IllegalArgumentException if arguments are invalid
   */
  public Order(int purchaseId, int purchaseDate, List<PurchaseItem> items, ShippingRate shippingRate) {
    if (purchaseId <= 0 || purchaseDate <= 0 || items == null || items.isEmpty() || shippingRate == null) {
      throw new IllegalArgumentException("Invalid order arguments");
    }
    _purchaseId = purchaseId;
    _purchaseDate = purchaseDate;
    _purchaseItems = new ArrayList<>(items);
    Collections.sort(_purchaseItems);
    _shippingRate = shippingRate;
    _extraServices = new ArrayList<>();
    _delivered = false;
  }

  /** @param rate transport modality rate to apply to this order */
  public void setShippingRate(ShippingRate rate) {
    if (rate != null) {
      _shippingRate = rate;
    }
  }

  /** @param service additional service to attach to this order */
  public void addExtraService(ExtraService service) {
    if (service != null) {
      _extraServices.add(service);
    }
  }

  /** @param services ordered list of additional services to attach */
  public void addExtraServices(List<ExtraService> services) {
    if (services == null) {
      return;
    }
    for (ExtraService service : services) {
      addExtraService(service);
    }
  }

  /** @return unmodifiable list of items in this order */
  public List<PurchaseItem> getPurchaseItems() {
    return Collections.unmodifiableList(_purchaseItems);
  }

  /** @return greatest base delivery time among the order's products */
  public int getBaseDeliveryTime() {
    int maxDelay = 0;
    for (PurchaseItem item : _purchaseItems) {
      if (item.getBaseDeliveryTime() > maxDelay) {
        maxDelay = item.getBaseDeliveryTime();
      }
    }
    return maxDelay;
  }

  /** @return delivery time after transport and service adjustments */
  public int getDeliveryTime() {
    int serviceDelay = 0;
    for (ExtraService service : _extraServices) {
      serviceDelay += service.getProcessingTime();
    }
    return getBaseDeliveryTime() + _shippingRate.getShippingTime() + serviceDelay;
  }

  /** @return expected delivery date */
  public int getDeliveryDate() {
    return _purchaseDate + getDeliveryTime();
  }

  /** @return total value of the order's product items */
  public double calculateItemsValue() {
    double total = 0.0;
    for (PurchaseItem item : _purchaseItems) {
      total += item.calculateTotalPrice();
    }
    return total;
  }

  /** @return processing cost for this order */
  public int calculateProcessingCost() {
    return calculateItemsValue() > 50.0 ? 0 : 5;
  }

  /** @return total order cost, including processing, shipping, and services */
  public double calculateTotalCost() {
    int serviceCost = 0;
    for (ExtraService service : _extraServices) {
      serviceCost += service.getCost();
    }
    return calculateProcessingCost() + _shippingRate.getCost() + serviceCost;
  }

  /** @return smallest product identifier in this order */
  public int getFirstProductId() {
    return _purchaseItems.get(0).getProductId();
  }

  /** @return transport modality and services joined in reverse addition order */
  public String getTransportDescription() {
    StringBuilder description = new StringBuilder(_shippingRate.toString());
    for (int i = _extraServices.size() - 1; i >= 0; i--) {
      description.append('+').append(_extraServices.get(i).toString());
    }
    return description.toString();
  }

  /** @param currentDate current ERP date @return whether delivery is due tomorrow */
  public boolean arrivesTomorrow(int currentDate) {
    return !_delivered && getDeliveryDate() == currentDate + 1;
  }

  /** @param currentDate date used for the arrival check @return whether the order arrived */
  public boolean hasOrderArrived(int currentDate) {
    return currentDate >= getDeliveryDate();
  }

  /** @return whether this order has already been marked delivered */
  public boolean isDelivered() {
    return _delivered;
  }

  /** Marks this order as delivered. */
  public void markDelivered() {
    _delivered = true;
  }

  @Override
  public int compareTo(Order other) {
    int dateCmp = Integer.compare(getDeliveryDate(), other.getDeliveryDate());
    if (dateCmp != 0) {
      return dateCmp;
    }
    return Integer.compare(getFirstProductId(), other.getFirstProductId());
  }

  private String headerString() {
    return _purchaseId
        + " - "
        + getTransportDescription()
        + " - "
        + getDeliveryDate()
        + " - "
        + String.format(Locale.ROOT, "%.2f", calculateTotalCost());
  }

  /** @return order summary representation including product identifiers */
  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder(headerString()).append(" - ");
    for (int i = 0; i < _purchaseItems.size(); i++) {
      if (i > 0) {
        sb.append(',');
      }
      sb.append(_purchaseItems.get(i).getProductId());
    }
    return sb.toString();
  }

  /** @return order header followed by indented purchase item lines */
  public String toDetailedString() {
    StringBuilder sb = new StringBuilder(headerString());
    for (PurchaseItem item : _purchaseItems) {
      sb.append("\n  ").append(item.toString());
    }
    return sb.toString();
  }
}
