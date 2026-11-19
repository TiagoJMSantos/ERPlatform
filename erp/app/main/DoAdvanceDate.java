package erp.app.main;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.Form;

/**
 * Advance the current date.
 */
class DoAdvanceDate extends Command<ErpManager> {

  DoAdvanceDate(ErpManager receiver) {
    super(Label.ADVANCE_DATE, receiver);
    //FIXME maybe define fields
  }

  @Override
  protected final void execute() throws CommandException {
    Form form = new Form();

    form.addIntegerField("days", Prompt.daysToAdvance());
    
    form.parse();
    int days = form.integerField("days");

    _receiver.advanceDate(days);

  }
}
