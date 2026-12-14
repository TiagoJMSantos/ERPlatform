package erp.app.purchase;

import erp.app.exception.UnknownPurchaseKeyException;
import erp.core.ErpManager;
import erp.core.exception.UnknownPurchaseByIdException;
import erp.core.purchase.Purchase;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Shows a purchase followed by each of its orders in detail.
 */
class DoShowPurchase extends Command<ErpManager> {

  DoShowPurchase(ErpManager receiver) {
    super(Label.SHOW_PURCHASE, receiver);
    addIntegerField("id", Prompt.purchaseId());
  }

  @Override
  protected final void execute() throws CommandException {
    int id = integerField("id");
    try {
      Purchase purchase = _receiver.getPurchaseById(id);
      _display.popup(purchase.toDetailedString());
    } catch (UnknownPurchaseByIdException e) {
      throw new UnknownPurchaseKeyException(id);
    }
  }
}
