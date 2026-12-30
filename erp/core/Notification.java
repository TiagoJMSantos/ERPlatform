package erp.core;

import erp.core.notification.NotificationType;
import erp.core.purchase.Order;
import java.io.Serializable;

/**
 * Represents a notification delivered by the ERP system for an order event.
 */
public class Notification implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final Order _order;
  private final NotificationType _type;
  private final String _message;

  /**
   * Creates a notification describing an order delivery event.
   *
   * @param order order that triggered the notification
   * @param type notification event type
   * @throws IllegalArgumentException if order or type is null
   */
  public Notification(Order order, NotificationType type) {
    if (order == null || type == null) {
      throw new IllegalArgumentException("Order and notification type cannot be null");
    }
    _order = order;
    _type = type;
    _message = type.getLabel() + ": " + order.toString();
  }

  /** @return order associated with this notification */
  public Order getOrder() {
    return _order;
  }

  /** @return event type of this notification */
  public NotificationType getType() {
    return _type;
  }

  /** @return formatted notification line */
  @Override
  public String toString() {
    return _message;
  }
}
