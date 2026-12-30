package erp.core.notification;

import erp.core.Notification;
import java.io.Serializable;

/**
 * Observer interface for entities reacting to order delivery notifications.
 */
public interface NotificationObserver extends Serializable {

  /**
   * Handles a newly emitted order notification.
   *
   * @param notification emitted notification
   */
  void update(Notification notification);
}
