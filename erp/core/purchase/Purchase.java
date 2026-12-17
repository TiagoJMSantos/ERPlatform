package erp.core.purchase;

import erp.core.client.Client;
import erp.core.company.Company;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Represents a client's purchase from one company on one date.
 */
public class Purchase implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final int _id;
  private final int _date;
  private final Client _client;
  private final Company _company;
  private final List<Order> _orders;
  private final List<PurchaseItem> _purchaseItems;

  /**
   * Creates a purchase.
   *
   * @param id purchase identifier
   * @param date purchase date
   * @param client purchasing client
   * @param company supplying company
   */
  public Purchase(int id, int date, Client client, Company company) {
    _id = id;
    _date = date;
    _client = client;
    _company = company;
    _orders = new ArrayList<>();
    _purchaseItems = new ArrayList<>();
  }

  /**
   * Sets the purchased lines, sorted by product identifier.
   *
   * @param items purchase lines
   */
  public void setPurchaseItems(List<PurchaseItem> items) {
    if (!_purchaseItems.isEmpty()) {
      return;
    }
    if (items != null) {
      _purchaseItems.addAll(items);
      Collections.sort(_purchaseItems);
    }
  }

  /**
   * Sets the split orders, sorted by delivery date and first product identifier.
   *
   * @param orders resulting orders
   */
  public void setOrders(List<Order> orders) {
    if (!_orders.isEmpty()) {
      return;
    }
    if (orders != null) {
      for (Order order : orders) {
        order.addObserver(_client);
        _orders.add(order);
      }
      Collections.sort(_orders);
    }
  }

  /** @return purchase identifier */
  public int getPurchaseId() {
    return _id;
  }

  /** @return purchase date */
  public int getPurchaseDate() {
    return _date;
  }

  /** @return purchasing client */
  public Client getPurchaseClient() {
    return _client;
  }

  /** @return supplying company */
  public Company getPurchaseCompany() {
    return _company;
  }

  /** @return unmodifiable list of purchased items */
  public List<PurchaseItem> getPurchaseItems() {
    return Collections.unmodifiableList(_purchaseItems);
  }

  /** @return unmodifiable list of orders in this purchase */
  public List<Order> getOrders() {
    return Collections.unmodifiableList(_orders);
  }

  /** @return total value of all purchased products */
  public double calculateProductsTotal() {
    double total = 0.0;
    for (PurchaseItem item : _purchaseItems) {
      total += item.calculateTotalPrice();
    }
    return total;
  }

  /** @return total cost of all orders (processing, shipping, and services) */
  public double calculateOrdersCost() {
    double total = 0.0;
    for (Order order : _orders) {
      total += order.calculateTotalCost();
    }
    return total;
  }

  /** @return total purchase price */
  public double calculateTotalPrice() {
    return calculateProductsTotal() + calculateOrdersCost();
  }

  /** @return purchase summary line */
  @Override
  public String toString() {
    return _id
        + " - "
        + _client.getClientsEmail()
        + " - "
        + _company.getCompanyId()
        + " - "
        + _date
        + " - "
        + String.format(Locale.ROOT, "%.2f", calculateProductsTotal())
        + " - "
        + String.format(Locale.ROOT, "%.2f", calculateOrdersCost())
        + " - "
        + String.format(Locale.ROOT, "%.2f", calculateTotalPrice());
  }

  /** @return detailed purchase representation including all orders and lines */
  public String toDetailedString() {
    StringBuilder sb = new StringBuilder(toString());
    for (Order order : _orders) {
      sb.append('\n').append(order.toDetailedString());
    }
    return sb.toString();
  }
}
