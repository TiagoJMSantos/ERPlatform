package erp.app.company;

import erp.app.exception.CompanyRegistrationFailedException;
import erp.core.ErpManager;
import erp.core.exception.DuplicateCompanyException;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.*;

/**
 * Register a new company.
 */
class DoRegisterCompany extends Command<ErpManager> {

  DoRegisterCompany(ErpManager receiver) {
    super(Label.REGISTER_COMPANY, receiver);
    //FIXME maybe define fields
  }



  @Override
  protected final void execute() throws CommandException {
    Form form = new Form();

    form.addStringField("name", Prompt.companyName());
    form.parse();
    String name = form.stringField("name");

    try {
      int id = _receiver.registerCompany(name);
      _display.popup(Message.registrationSuccessful(id));
    } catch (DuplicateCompanyException e) {
      throw new CompanyRegistrationFailedException(name);
    }

  }
}
