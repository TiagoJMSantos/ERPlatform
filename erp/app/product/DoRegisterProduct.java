package erp.app.product;

import erp.app.exception.ProductRegistrationFailedException;
import erp.core.ErpManager;
import erp.core.exception.UnknownCategoryException;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.*;

//FIXME maybe import classes

/**
 * Registers a product in the system's global registry. The extra fields of the
 * imported type are only asked for once that type is chosen, so a new product
 * type only adds its own branch here.
 */
class DoRegisterProduct extends Command<ErpManager> {

  DoRegisterProduct(ErpManager receiver) {
    super(Label.REGISTER_PRODUCT, receiver);
    //FIXME maybe define fields
  }

  @Override
  protected final void execute() throws CommandException {
    Form form = new Form();

    form.addStringField("type", Prompt.productType());
    form.parse();
    String type = form.stringField("type").trim();

    Form form2 = new Form();
    form2.addStringField("name", Prompt.productName());
    form2.addIntegerField("price", Prompt.basePrice());
    form2.addStringField("category", Prompt.productCategory());
    form2.addIntegerField("baseDeliveryTime", Prompt.baseDelay());
    form2.parse();

    String name = form2.stringField("name");
    int price = form2.integerField("price");
    String category = form2.stringField("category");
    int deliveryTime = form2.integerField("baseDeliveryTime");

    int id = 0;

    try {
      if (type.equals("NACIONAL")) {
        id = _receiver.registerNationalProduct(name, price, deliveryTime, category);
      } else if (type.equals("IMPORTADO")) {
        Form form3 = new Form();

        form3.addStringField("country", Prompt.originCountry()); 
        form3.addRealField("tax", Prompt.customsTax());          
        form3.parse();

        String country = form3.stringField("country");
        double tax = form3.realField("tax");

        id = _receiver.registerImportedProduct(name, price, deliveryTime, category, country, tax);
      }
      _display.popup(Message.registrationSuccessful(id));
    } catch (UnknownCategoryException err) {
      throw new ProductRegistrationFailedException(name);
    }      
  }
}
