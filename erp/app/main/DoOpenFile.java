package erp.app.main;

import erp.app.exception.FileOpenFailedException;
import erp.core.ErpManager;
import erp.core.exception.ImportFileException;
import erp.core.exception.UnavailableFileException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.*;
import java.io.IOException;
import erp.core.exception.MissingFileAssociationException;

/**
 * Replaces the current state of the application with the state previously saved to a
 * file. Asks for the file name.
 */
class DoOpenFile extends Command<ErpManager> {

   DoOpenFile(ErpManager receiver) {
     super(Label.OPEN_FILE, receiver);
     //FIXME maybe define fields
   }

   @Override
   protected final void execute() throws CommandException {
      if (_receiver.hasChanged()) {
        if (Form.confirm(Prompt.saveBeforeExit())) {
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
            e.printStackTrace();
          }
        }
      }

      Form form = new Form();

      form.addStringField("filename", Prompt.openFile());
      form.parse();

      String filename = form.stringField("filename");

      try {
        _receiver.load(filename);
      } catch(UnavailableFileException err) {
        throw new FileOpenFailedException(err);
      }

   }
}
