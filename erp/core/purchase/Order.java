package erp.core.purchase;

import erp.core.ExtraService;
import erp.core.Notification;
import erp.core.notification.NotificationObserver;
import erp.core.notification.NotificationType;
import erp.core.transport.OrderTransport;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Represents one shipment belonging to a purchase.
 */
@SuppressWarnings("serial")
public class Order implements Serializable, Comparable<Order> {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final int _purchaseId;
  private final int _purchaseDate;
  private final List<PurchaseItem> _purchaseItems;
  private OrderTransport _transport;
  private final List<NotificationObserver> _observers;
  private boolean _delivered;

  /**
   * Creates an order belonging to a purchase.
   *
   * @param purchaseId owning purchase identifier
   * @param purchaseDate date when the purchase was made
   * @param items purchase lines included in this order
   * @param transport transport component applied to this order
   * @throws IllegalArgumentException if arguments are invalid
   */
  public Order(int purchaseId, int purchaseDate, List<PurchaseItem> items, OrderTransport transport) {
    if (purchaseId <= 0 || purchaseDate <= 0 || items == null || items.isEmpty() || transport == null) {
      throw new IllegalArgumentException("Invalid order arguments");
    }
    _purchaseId = purchaseId;
    _purchaseDate = purchaseDate;
    _purchaseItems = new ArrayList<>(items);
    Collections.sort(_purchaseItems);
    _transport = transport;
    _observers = new ArrayList<>();
    _delivered = false;
  }

  /** @param transport transport component to apply to this order */
  public void setTransport(OrderTransport transport) {
    if (transport != null) {
      _transport = transport;
    }
  }

  /** @param service additional service to decorate onto this order's transport */
  public void addExtraService(ExtraService service) {
    if (service != null) {
      _transport = service.decorate(_transport);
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

  /** Adds an observer to notify on delivery status transitions.
   * @param observer observer to notify on delivery status transitions */
  public void addObserver(NotificationObserver observer) {
    if (observer != null && !_observers.contains(observer)) {
      _observers.add(observer);
    }
  }

  /** Removes a previously registered delivery observer.
   * @param observer observer to detach */
  public void removeObserver(NotificationObserver observer) {
    _observers.remove(observer);
  }

  private void notifyObservers(Notification notification) {
    for (NotificationObserver observer : _observers) {
      observer.update(notification);
    }
  }

  /**
   * Evaluates delivery status for the given day and notifies registered observers.
   *
   * @param currentDate current ERP date
   */
  public void checkDeliveryStatus(int currentDate) {
    if (_delivered) {
      return;
    }
    if (arrivesTomorrow(currentDate)) {
      notifyObservers(new Notification(this, NotificationType.DELIVERY_TOMORROW));
    } else if (hasOrderArrived(currentDate)) {
      markDelivered();
      notifyObservers(new Notification(this, NotificationType.DELIVERED));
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
    return getBaseDeliveryTime() + _transport.getDeliveryTime();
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

  /** Returns the processing cost for this order.
   * @return processing cost for this order */
  public int calculateProcessingCost() {
    long totalCents = 0L;
    for (PurchaseItem item : _purchaseItems) {
      totalCents += Math.round(item.getUnitPrice() * 100.0) * item.getAmount();
    }
    return totalCents > 5000L ? 0 : 5;
  }

  /** @return total order cost, including processing, shipping, and services */
  public double calculateTotalCost() {
    return calculateProcessingCost() + _transport.getCost();
  }

  /** @return smallest product identifier in this order */
  public int getFirstProductId() {
    return _purchaseItems.get(0).getProductId();
  }

  /** @return transport modality and services joined in reverse addition order */
  public String getTransportDescription() {
    return _transport.getDescription();
  }

  private boolean arrivesTomorrow(int currentDate) {
    return !_delivered && getDeliveryDate() == currentDate + 1;
  }

  private boolean hasOrderArrived(int currentDate) {
    return currentDate >= getDeliveryDate();
  }

  private void markDelivered() {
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
