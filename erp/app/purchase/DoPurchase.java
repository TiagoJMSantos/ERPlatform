package erp.app.purchase;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.core.Basket;
import erp.core.exception.UnknownClientByEmailException;
import erp.core.exception.UnknownCompanyByIdException;
import erp.app.exception.UnknownClientKeyException;
import erp.app.exception.UnknownCompanyKeyException;
import pt.tecnico.uilib.forms.Form;

/**
 * Starts (or resumes) a purchase: it asks whose basket, at which company, and
 * opens the basket menu over it.
 *
 * <p>The purchase itself is not made here — it is the basket menu's
 * {@code Finalizar compra} that turns the basket into a purchase. Since the
 * basket belongs to the client, leaving the menu without checking out keeps
 * everything for the next visit.</p>
 */
class DoPurchase extends Command<ErpManager> {

  DoPurchase(ErpManager receiver) {
    super(Label.DO_PURCHASE, receiver);
    //FIXME maybe define fields
  }

  @Override
  protected final void execute() throws CommandException {
    Form form = new Form();
    form.addStringField("email", erp.app.client.Prompt.clientId());
    form.addIntegerField("id", erp.app.company.Prompt.companyId());
    form.parse();
    
    String clientEmail = form.stringField("email");
    int companyId = form.integerField("id");
    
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