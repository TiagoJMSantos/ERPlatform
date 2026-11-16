package erp.app.client;

import java.util.Collection;

import erp.core.ErpManager;
import erp.core.client.*;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
//FIXME maybe import classes

/**
 * Show all clients (ordered lexicographically by name).
 */
class DoShowClients extends Command<ErpManager> {

  DoShowClients(ErpManager receiver) {
    super(Label.SHOW_CLIENTS, receiver);
  }

  @Override
  protected final void execute() {
    Collection<Client> clients = _receiver.getClients();
      for (Client client: clients) {
        _display.addLine(client.toString());
      }

    _display.display();
  }
}
