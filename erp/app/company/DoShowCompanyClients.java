package erp.app.company;

import erp.app.exception.UnknownCompanyKeyException;
import erp.core.ErpManager;
import erp.core.client.Client;
import erp.core.exception.UnknownCompanyByIdException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Shows the clients that have interacted with a company (ordered by email).
 */
class DoShowCompanyClients extends Command<ErpManager> {

  DoShowCompanyClients(ErpManager receiver) {
    super(Label.SHOW_COMPANY_CLIENTS, receiver);
    addIntegerField("id", Prompt.companyId());
  }

  @Override
  protected final void execute() throws CommandException {
    int id = integerField("id");
    try {
      for (Client client : _receiver.getCompanyClients(id)) {
        _display.addLine(client.toString());
      }
      _display.display();
    } catch (UnknownCompanyByIdException e) {
      throw new UnknownCompanyKeyException(id);
    }
  }
}
