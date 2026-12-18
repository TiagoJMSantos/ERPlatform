package erp.core.notification;

import erp.core.Notification;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Default notification delivery mechanism storing pending notifications per client.
 */
@SuppressWarnings("serial")
public class DefaultNotificationDelivery implements NotificationDelivery {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final List<Notification> _notifications = new ArrayList<>();

  @Override
  public void deliver(Notification notification) {
    if (notification != null) {
      _notifications.add(notification);
    }
  }

  @Override
  public List<Notification> consumeNotifications() {
    List<Notification> copy = Collections.unmodifiableList(new ArrayList<>(_notifications));
    _notifications.clear();
    return copy;
  }
}
