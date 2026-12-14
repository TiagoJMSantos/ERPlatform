package erp.core.notification;

import erp.core.Notification;
import java.io.Serializable;
import java.util.List;

/**
 * Mechanism responsible for delivering and collecting client notifications.
 */
public interface NotificationDelivery extends Serializable {

  /**
   * Delivers a notification to the client channel.
   *
   * @param notification notification to deliver
   */
  void deliver(Notification notification);

  /**
   * Returns and consumes all pending notifications in delivery order.
   *
   * @return unmodifiable list of pending notifications
   */
  List<Notification> consumeNotifications();
}
