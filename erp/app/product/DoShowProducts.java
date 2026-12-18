package erp.app.product;

import java.util.List;

import erp.core.ErpManager;
import erp.core.product.Product;

import pt.tecnico.uilib.menus.Command;

/**
 * Show all products (ordered by id).
 */
class DoShowProducts extends Command<ErpManager> {

  DoShowProducts(ErpManager receiver) {
    super(Label.SHOW_PRODUCTS, receiver);
  }

  @Override
  protected final void execute() {
    List<Product> products = _receiver.getProducts();
    for (Product product: products) {
      _display.addLine(product.toString());
    }
    _display.display();
  }
}
