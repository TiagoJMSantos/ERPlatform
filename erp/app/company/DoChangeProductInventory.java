package erp.app.company;

import erp.app.exception.UnknownCompanyKeyException;
import erp.app.exception.UnknownProductKeyException;
import erp.core.ErpManager;
import erp.core.exception.InvalidPriceMultiplierException;
import erp.core.exception.InvalidStockChangingException;
import erp.core.exception.InvalidStockCreatingException;
import erp.core.exception.UnknownCompanyByIdException;
import erp.core.exception.UnknownProductByIdException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Changes what a company holds of a product — the amount is added to its
 * inventory and the factor replaces the previous one — starting the supply if
 * the company did not offer the product yet.
 *
 * <p>Reaching zero units only makes the product unavailable at that company: the
 * product itself stays in the system.</p>
 */
class DoChangeProductInventory extends Command<ErpManager> {

  DoChangeProductInventory(ErpManager receiver) {
    super(Label.CHANGE_PRODUCT_INVENTORY, receiver);
    addIntegerField("companyId", Prompt.companyId());
    addIntegerField("productId", erp.app.product.Prompt.productId());
    addIntegerField("amount", Prompt.amountToUpdate());
    addRealField("multiplier", Prompt.priceFactor());
  }

  @Override
  protected final void execute() throws CommandException {
    int companyId = integerField("companyId");
    int productId = integerField("productId");
    int amount = integerField("amount");
    double multiplier = realField("multiplier");

    try {
      _receiver.updateStock(companyId, productId, amount, multiplier);
      _display.popup(Message.supplySuccessful(companyId, productId));
    } catch (UnknownCompanyByIdException e) {
      throw new UnknownCompanyKeyException(companyId);
    } catch (UnknownProductByIdException e) {
      throw new UnknownProductKeyException(productId);
    } catch (InvalidPriceMultiplierException
        | InvalidStockChangingException | InvalidStockCreatingException e) {
      _display.popup(Message.cannotChangeInventory(productId));
    }
  }
}
