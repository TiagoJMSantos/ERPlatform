package erp.app.client;

import erp.core.ErpManager;
import erp.core.client.*;
import erp.core.exception.UnknownClientByEmailException;
import erp.app.exception.UnknownClientKeyException;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.*;
//FIXME maybecore. import classes

/**
 * Show a specific client. Asks the id of the client to show, and then show it to the user.
 */
class DoShowClient extends Command<ErpManager> {

  DoShowClient(ErpManager receiver) {
    super(Label.SHOW_CLIENT, receiver);
    //FIXME maybe define fields
  }

  @Override
  protected final void execute() throws CommandException {
    Form form = new Form();

    form.addStringField("email", Prompt.clientId());
    form.parse();
    String email = form.stringField("email");
    try {
      Client outputClient = _receiver.getClientByEmail(email);
      _display.addLine(outputClient.toString());
      _display.display(); 
    } catch (UnknownClientByEmailException err) {
      throw new UnknownClientKeyException(email);
    }
  }
}
