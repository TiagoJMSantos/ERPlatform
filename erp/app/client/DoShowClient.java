package erp.app.client;

import erp.app.exception.UnknownClientKeyException;
import erp.core.ErpManager;
import erp.core.client.Client;
import erp.core.exception.UnknownClientByEmailException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Show a specific client. Asks the id of the client to show, and then show it to the user.
 */
class DoShowClient extends Command<ErpManager> {

  DoShowClient(ErpManager receiver) {
    super(Label.SHOW_CLIENT, receiver);
    addStringField("email", Prompt.clientId());
  }

  @Override
  protected final void execute() throws CommandException {
    String email = stringField("email");
    try {
      Client outputClient = _receiver.getClientByEmail(email);
      _display.addLine(outputClient.toString());
      _display.display();
    } catch (UnknownClientByEmailException err) {
      throw new UnknownClientKeyException(email);
    }
  }
}
