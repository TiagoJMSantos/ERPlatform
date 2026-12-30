package erp.app.product;

import erp.app.exception.UnknownProductKeyException;
import erp.core.ErpManager;
import erp.core.exception.UnknownProductByIdException;
import erp.core.product.Product;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Show a specific product.
 */
class DoShowProduct extends Command<ErpManager> {

  DoShowProduct(ErpManager receiver) {
    super(Label.SHOW_PRODUCT, receiver);
    addIntegerField("id", Prompt.productId());
  }

  @Override
  protected final void execute() throws CommandException {
    int id = integerField("id");
    try {
      Product outputProduct = _receiver.getProductById(id);
      _display.addLine(outputProduct.toString());
      _display.display();
    } catch (UnknownProductByIdException err) {
      throw new UnknownProductKeyException(id);
    }
  }
}
