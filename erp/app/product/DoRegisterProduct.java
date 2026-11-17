package erp.app.product;

import erp.app.exception.ProductRegistrationFailedException;

import erp.core.ErpManager;
import erp.core.exception.UnknownCategoryException;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.*;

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

  /**
   * Populates a form with the common input fields shared by all product types
   * (name, base price, category, and base delivery time).
   *
   * @param form the {@link Form} instance to add the common fields for the user to input
   */
  private void createFields(Form form) {
    form.addStringField("name", Prompt.productName());
    form.addIntegerField("price", Prompt.basePrice());
    form.addStringField("category", Prompt.productCategory());
    form.addIntegerField("baseDeliveryTime", Prompt.baseDelay());
  }

  @Override
  protected final void execute() throws CommandException {
    Form form = new Form();

    form.addStringField("type", Prompt.productType());
    form.parse();
    String type = form.stringField("type").trim();

    Form form2 = new Form();
    createFields(form2);
    form2.parse();

    String name = form2.stringField("name");
    int price = form2.integerField("price");
    String category = form2.stringField("category");
    int deliveryTime = form2.integerField("baseDeliveryTime");

    try {
      int id = switch (type) {
        case "NACIONAL" -> _receiver.registerNationalProduct(name, price, deliveryTime, category);
        case "IMPORTADO" -> registerImportedProduct(name, price, deliveryTime, category);
        default -> throw new ProductRegistrationFailedException(name);
      };

      _display.popup(Message.registrationSuccessful(id));
    } catch (UnknownCategoryException | IllegalArgumentException err) {
      throw new ProductRegistrationFailedException(name);
    }      
  }

  /**
   * Prompts the user for the extra fields specific to an imported product
   * (origin country and customs tax) and registers it in the system.
   *
   * @param name         the name of the product
   * @param price        the base price of the product
   * @param deliveryTime the base delivery delay in days
   * @param category     the product category name
   * @return the unique identifier assigned to the newly registered product
   * @throws UnknownCategoryException if the specified category does not exist
   */
  private int registerImportedProduct(String name, int price, int deliveryTime, String category) throws UnknownCategoryException {
    Form form3 = new Form();

    form3.addStringField("country", Prompt.originCountry()); 
    form3.addRealField("tax", Prompt.customsTax());          
    form3.parse();

    String country = form3.stringField("country");
    double tax = form3.realField("tax");

    return _receiver.registerImportedProduct(name, price, deliveryTime, category, country, tax);
  }

}
