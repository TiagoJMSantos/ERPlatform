package erp.app.main;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;
import java.io.IOException;
import erp.core.exception.MissingFileAssociationException;
import pt.tecnico.uilib.forms.Form;

/**
 * Saves the current state of the application to a file using the serialization
 * mechanism. If no file is currently associated with the application, asks the user for
 * the name of the file to save to.
 */
class DoSaveFile extends Command<ErpManager> {

  DoSaveFile(ErpManager receiver) {
    super(Label.SAVE_FILE, receiver);
  }

  @Override
  protected final void execute() {
    try {
      if (!_receiver.hasAssociatedFile()) {
        Form form = new Form();
        form.addStringField("filename", Prompt.newSaveAs());
        form.parse();
      
        String filename = form.stringField("filename");
        _receiver.saveAs(filename);
      } else if (_receiver.hasChanged()) {
        _receiver.save();
      }
    } catch (MissingFileAssociationException | IOException e) {
      // Ignore save failure gracefully without polluting stderr
    }
    
  }
}
