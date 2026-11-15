package erp.core;

import erp.core.Erp;
import erp.core.exception.*;
import erp.core.company.*;
import erp.core.product.*;
import erp.core.client.*;

import java.util.List;

import java.io.*;
//FIXME maybe import classes

/**
 * The façade of the ERP core: the single entry point through which the
 * application interacts with the domain.
 *
 * <p><b>Façade</b> pattern.</p>
 */
public class ErpManager implements Serializable {

  /** The object doing all the actual work. */
  private Erp _erp = new Erp();

  // Register objects called in the app directory

  public int registerCompany(String name) throws DuplicateCompanyException {
    return _erp.registerCompany(name);
  }

  public void registerClient(String name, String email) throws DuplicateClientException {
    _erp.registerClient(name, email);
  }

  public int registerNationalProduct(String name, int basePrice, int baseDeliveryTime, String categoryName) 
  throws UnknownCategoryException{
    return _erp.registerNationalProduct(name, basePrice, baseDeliveryTime, categoryName);
  }

  public int registerImportedProduct(String name, int basePrice, int baseDeliveryTime, String categoryName, String country, double tariff) 
  throws UnknownCategoryException{
    return _erp.registerImportedProduct(name, basePrice, baseDeliveryTime, categoryName, country, tariff);
  }

  // UPDATERS

  public void updateStock(int companyId, int productId, int delta, double multiplier)
  throws InvalidPriceMultiplierException, InvalidStockChangingException, 
      InvalidStockCreatingException, UnknownCompanyByIdException, 
      UnknownProductByIdException {
    _erp.updateStock(companyId, productId, delta, multiplier);
  }

  // GETTERS FOR COMMANDS

  public List<Company> getCompanies() {
    return _erp.getCompanies();
  }

  public Company getCompanyById(int id) throws UnknownCompanyByIdException {
    return _erp.getCompanyById(id);
  }

  public List<InventoryItemDetails> getCompanyProducts(int id) throws UnknownCompanyByIdException {
    return _erp.getCompanyProducts(id);
  }

  public Client getClientByEmail(String email) throws UnknownClientByEmailException {
    return _erp.getClientByEmail(email);
  }

  public List<Client> getClients() {
    return _erp.getClients();
  }

  public List<Product> getProducts() {
    return _erp.getProducts();
  }

  public Product getProductById(int id) throws UnknownProductByIdException {
    return _erp.getProductById(id);
  }

  // --- persistence -------------------------------------------------------

  /**
   * Saves the serialized application's state into the file associated to the current Erp
   * application
   *
   * @throws FileNotFoundException if for some reason the file cannot be created or opened. 
   * @throws MissingFileAssociationException if the current library does not have a file.
   * @throws IOException if there is some error while serializing the state of the network to disk.
   **/
  public void save() throws MissingFileAssociationException, IOException {
    //FIXME implement method
  }

  /**
   * Saves the serialized application's state into the specified file. The current Erp
   * application is associated to this file.
   *
   * @param filename the name of the file.
   * @throws FileNotFoundException if for some reason the file cannot be created or opened.
   * @throws MissingFileAssociationException if the current library does not have a file.
   * @throws IOException if there is some error while serializing the state of the network to disk.
   **/
  public void saveAs(String filename) throws MissingFileAssociationException, IOException {
    //FIXME implement method
  }

  /**
   * Loads the previously serialized application's state as set it as the current Erp
   * application.
   *
   * @param filename name of the file containing the serialized application's state
   *        to load.
   * @throws UnavailableFileException if the specified file does not exist or there is
   *         an error while processing this file.
   **/
  public void load(String filename) throws UnavailableFileException {
    try {
      if (filename != null && !filename.isEmpty())
        _erp.importFile(this, filename);
    } catch (IOException | UnrecognizedEntryException e) {
      throw new UnavailableFileException(filename);
    }
  }

  /**
   * Read text input file and initializes the current application (which should be empty)
   * with the domain entities representeed in the import file.
   *
   * @param datafile name of the text input file
   * @throws ImportFileException if some error happens during the processing of the
   * import file.
   **/
  public void importFile(String filename) throws ImportFileException {
    try {
      if (filename != null && !filename.isEmpty())
        _erp.importFile(this, filename);
    } catch (IOException | UnrecognizedEntryException /* FIXME maybe other exceptions */ e) {
      throw new ImportFileException(filename, e);
    }
  }
}
