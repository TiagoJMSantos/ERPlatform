package erp.app.client;

import erp.app.exception.ClientRegistrationFailedException;

import erp.core.ErpManager;
import erp.core.exception.DuplicateClientException;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.*;
//FIXME maybe import classes

/** 
 * Registers a client. Asks the name and email of the new client to the user. The e-mail
 * address is its identifier, so it must be new.
 */
class DoRegisterClient extends Command<ErpManager> {

  DoRegisterClient(ErpManager receiver) {
    super(Label.REGISTER_CLIENT, receiver);
    //FIXME maybe define fields
  }

  @Override
  protected final void execute() throws CommandException {
    Form form = new Form();

    form.addStringField("name", Prompt.clientName());
    form.addStringField("email", Prompt.clientEMail());
    form.parse();
    String name = form.stringField("name");
    String email = form.stringField("email");

    if (name.trim().equals("")) {
      throw new ClientRegistrationFailedException(name, email);
    }

    try {
      _receiver.registerClient(name, email);
      _display.popup(Message.registrationSuccessful(email));
    } catch (DuplicateClientException | IllegalArgumentException e) {
      throw new ClientRegistrationFailedException(name, email);
    }

  }
}
