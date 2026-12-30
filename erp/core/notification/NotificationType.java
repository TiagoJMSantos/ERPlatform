package erp.core.notification;

/**
 * Event types associated with order delivery notifications.
 */
public enum NotificationType {
  DELIVERY_TOMORROW("ENTREGA_AMANHA"),
  DELIVERED("ENTREGUE");

  private final String _label;

  NotificationType(String label) {
    _label = label;
  }

  /** @return external label used in notification display */
  public String getLabel() {
    return _label;
  }
}
