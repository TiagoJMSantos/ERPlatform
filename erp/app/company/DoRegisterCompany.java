package erp.app.company;

import erp.core.ErpManager;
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
    Form form = new Form("Titulo");

    form.addStringField("name", Prompt.companyName());
    form.parse();

    _receiver.registerCompany(form.stringField("name"));

  }
}
