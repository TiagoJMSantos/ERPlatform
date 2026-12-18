package erp.app.purchase;

import erp.app.exception.UnknownClientKeyException;
import erp.app.exception.UnknownCompanyKeyException;
import erp.core.Basket;
import erp.core.ErpManager;
import erp.core.exception.UnknownClientByEmailException;
import erp.core.exception.UnknownCompanyByIdException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Starts (or resumes) a purchase: it asks whose basket, at which company, and
 * opens the basket menu over it.
 */
class DoPurchase extends Command<ErpManager> {

  DoPurchase(ErpManager receiver) {
    super(Label.DO_PURCHASE, receiver);
    addStringField("email", erp.app.client.Prompt.clientId());
    addIntegerField("id", erp.app.company.Prompt.companyId());
  }

  @Override
  protected final void execute() throws CommandException {
    String clientEmail = stringField("email");
    int companyId = integerField("id");

    try {
      Basket basket = _receiver.getOrCreateBasket(clientEmail, companyId);
      (new erp.app.basket.Menu(_receiver, basket)).open();
    } catch (UnknownClientByEmailException e) {
      throw new UnknownClientKeyException(clientEmail);
    } catch (UnknownCompanyByIdException e) {
      throw new UnknownCompanyKeyException(companyId);
    }
  }
}
