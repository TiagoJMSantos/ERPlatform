package erp.app.company;

import java.util.List;

import erp.app.exception.ProductNotSuppliedException;
import erp.app.exception.UnknownCompanyKeyException;

import erp.core.ErpManager;
import erp.core.company.*;
import erp.core.exception.UnknownCompanyByIdException;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.*;
//FIXME maybe import classes

/** 
 * Shows what a company supplies: product, units, price factor and selling price.
 */
class DoShowCompanyProducts extends Command<ErpManager> {

  DoShowCompanyProducts(ErpManager receiver) {
    super(Label.SHOW_COMPANY_PRODUCTS, receiver);
    //FIXME maybe define fields
  }

  @Override
  protected final void execute() throws CommandException {
    Form form = new Form();

    form.addIntegerField("id", Prompt.companyId());
    form.parse();

    int companyId = form.integerField("id");

    try {
      List<InventoryItemDetails> items = _receiver.getCompanyProducts(companyId);
      for(InventoryItemDetails item: items)
        _display.addLine(item.toString());
      _display.display();
    } catch(UnknownCompanyByIdException e) {
      throw new UnknownCompanyKeyException(companyId);
    }

  }
}
