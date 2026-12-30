package erp.app.company;

import erp.app.exception.UnknownCompanyKeyException;
import erp.core.ErpManager;
import erp.core.company.InventoryItemDetails;
import erp.core.exception.UnknownCompanyByIdException;
import java.util.List;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Shows what a company supplies: product, units, price factor and selling price.
 */
class DoShowCompanyProducts extends Command<ErpManager> {

  DoShowCompanyProducts(ErpManager receiver) {
    super(Label.SHOW_COMPANY_PRODUCTS, receiver);
    addIntegerField("id", Prompt.companyId());
  }

  @Override
  protected final void execute() throws CommandException {
    int companyId = integerField("id");
    try {
      List<InventoryItemDetails> items = _receiver.getCompanyProducts(companyId);
      for (InventoryItemDetails item : items) {
        _display.addLine(item.toString());
      }
      _display.display();
    } catch (UnknownCompanyByIdException e) {
      throw new UnknownCompanyKeyException(companyId);
    }
  }
}
