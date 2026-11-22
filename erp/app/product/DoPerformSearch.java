package erp.app.product;

import erp.app.exception.UnknownProductKeyException;
import erp.core.ErpManager;
import erp.core.SearchCriterion.*;
import erp.core.exception.UnknownSearchCriterionException;
import erp.core.product.Product;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.*;

/**
 * Searches the product registry by one of the criteria the core offers.
 */
class DoPerformSearch extends Command<ErpManager> {

  DoPerformSearch(ErpManager receiver) {
    super(Label.PERFORM_SEARCH, receiver);
    addOptionField("criterion", Prompt.searchCriterion(), receiver.getSearchCriteria());
    addStringField("term", Prompt.searchTerm());
  }

  @Override
  protected final void execute() throws CommandException {
    String criterion = optionField("criterion");
    String term = stringField("term");

    try {
      for (Product product : _receiver.searchProducts(criterion, term)) {
        _display.addLine(product.toString());
      }
      _display.display();
    } catch (UnknownSearchCriterionException e) {
      throw new UnknownProductKeyException(1);
    }
  }
}
