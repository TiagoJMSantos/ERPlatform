package erp.app.purchase;

import erp.core.ErpManager;
import erp.core.purchase.Purchase;
import pt.tecnico.uilib.menus.Command;

/**
 * Shows all purchases (ordered by id).
 */
class DoShowPurchases extends Command<ErpManager> {

  DoShowPurchases(ErpManager receiver) {
    super(Label.SHOW_PURCHASES, receiver);
  }

  @Override
  protected final void execute() {
    for (Purchase purchase : _receiver.getPurchases()) {
      _display.addLine(purchase.toString());
    }
    _display.display();
  }
}
