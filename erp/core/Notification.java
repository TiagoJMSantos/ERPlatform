package erp.core;

import erp.core.purchase.Order;
import java.io.Serializable;

/**
 * Represents a notification delivered by the ERP system for an order event.
 */
public class Notification implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final String _message;

  /**
   * Creates a notification describing an order delivery event.
   *
   * @param order order that triggered the notification
   * @param today {@code true} if delivered today, {@code false} if due tomorrow
   * @throws IllegalArgumentException if order is null
   */
  public Notification(Order order, boolean today) {
    if (order == null) {
      throw new IllegalArgumentException("Order cannot be null");
    }
    _message = (today ? "ENTREGUE: " : "ENTREGA_AMANHA: ") + order.toString();
  }

  /** @return formatted notification line */
  @Override
  public String toString() {
    return _message;
  }
}
