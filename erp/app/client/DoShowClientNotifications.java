package erp.app.client;

import erp.app.exception.UnknownClientKeyException;
import erp.core.ErpManager;
import erp.core.Notification;
import erp.core.exception.UnknownClientByEmailException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Shows and consumes a client's pending notifications.
 */
class DoShowClientNotifications extends Command<ErpManager> {

  DoShowClientNotifications(ErpManager receiver) {
    super(Label.SHOW_CLIENT_NOTIFICATIONS, receiver);
    addStringField("email", Prompt.clientId());
  }

  @Override
  protected final void execute() throws CommandException {
    String email = stringField("email");
    try {
      for (Notification notification : _receiver.consumeClientNotifications(email)) {
        _display.addLine(notification.toString());
      }
      _display.display();
    } catch (UnknownClientByEmailException e) {
      throw new UnknownClientKeyException(email);
    }
  }
}
