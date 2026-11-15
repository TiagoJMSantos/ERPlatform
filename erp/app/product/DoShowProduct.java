package erp.app.product;

import erp.app.exception.UnknownProductKeyException;
import erp.core.ErpManager;
import erp.core.product.*;
import erp.core.exception.UnknownProductByIdException;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.*;
//FIXME maybe import classes

/**
 * Show a specific product.
 */
class DoShowProduct extends Command<ErpManager> {

  DoShowProduct(ErpManager receiver) {
    super(Label.SHOW_PRODUCT, receiver);
    //FIXME maybe define fields
  }

  @Override
  protected final void execute() throws CommandException {
    Form form = new Form("Titulo");

    form.addIntegerField("id", Prompt.productId());
    form.parse();

    int id = form.integerField("id");
    try {
      Product outputProduct = _receiver.getProductById(id);
      
      _display.addLine(outputProduct.toString());
      _display.display();
    } catch(UnknownProductByIdException err) {
      throw new UnknownProductKeyException(id);
    }
  }
}
