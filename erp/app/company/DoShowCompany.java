package erp.app.company;

import erp.app.exception.UnknownCompanyKeyException;
import erp.core.ErpManager;
import erp.core.company.Company;
import erp.core.exception.UnknownCompanyByIdException;
import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
//FIXME maybe import classes

/**
 * Show a specific company.
 */
class DoShowCompany extends Command<ErpManager> {

  DoShowCompany(ErpManager receiver) {
    super(Label.SHOW_COMPANY, receiver);
    //FIXME maybe define fields
  }
  
  @Override
  protected final void execute() throws CommandException {
    Form form = new Form("Titulo");

    form.addIntegerField("id", Prompt.companyId());
    form.parse();
    int id = form.integerField("id");
    try {
      Company outputCompany = _receiver.getCompanyById(id);
      _display.addLine(outputCompany.toString());
      _display.display(); 
    } catch (UnknownCompanyByIdException err) {
      throw new UnknownCompanyKeyException(id);
    }
  }
}
