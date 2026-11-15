package erp.app.company;

import java.util.List;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.core.company.*;
//FIXME maybe import classes

/**
 * Show all companies (ordered by id).
 */
class DoShowCompanies extends Command<ErpManager> {

  DoShowCompanies(ErpManager receiver) {
    super(Label.SHOW_COMPANIES, receiver);
    //FIXME maybe define fields
  }

  @Override
  protected final void execute() throws CommandException {
    List<Company> _companies = _receiver.getCompanies();
    _display.addLine("--------------------------------------------");
    for (Company company: _companies) {
      _display.addLine(company.toString());
    }
    _display.addLine("--------------------------------------------");
    _display.display();
  }
}
