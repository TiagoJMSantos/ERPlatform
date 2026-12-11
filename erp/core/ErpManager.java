package erp.core;

import erp.core.Erp;
import erp.core.exception.*;
import erp.core.company.*;
import erp.core.product.*;
import erp.core.client.*;

import java.util.List;
import java.util.Collection;

import java.io.*;

/**
 * The façade of the ERP core: the single entry point through which the
 * application interacts with the domain.
 *
 * <p><b>Façade</b> pattern.</p>
 */
public class ErpManager implements Serializable {

  /** Serial version UID. */
  private static final long serialVersionUID = 202608261200L;

  /** The object doing all the actual work. */
  private Erp _erp = new Erp();

  /** Flag that indicates if the system's state has changed after the last save. */
  private boolean _changed = false;

  /** Save file name. */
  private String _saveFile = null;

  // Register objects called in the app directory

  /** @see Erp#registerCompany(String) */
  public int registerCompany(String name) throws IllegalArgumentException {
    int id =  _erp.registerCompany(name);
    _changed = true;
    return id;
  }

  /** @see Erp#registerClient(String, String) */
  public void registerClient(String name, String email) 
  throws DuplicateClientException, IllegalArgumentException {
    _erp.registerClient(name, email);
    _changed = true;
  }

  /** @see Erp#registerNationalProduct(String, int, int, String) */
  public int registerNationalProduct(String name, int basePrice, 
    int baseDeliveryTime, String categoryName) 
  throws UnknownCategoryException, IllegalArgumentException {
    int id = _erp.registerNationalProduct(name, basePrice, baseDeliveryTime, categoryName);
    _changed = true;
    return id;
  }

  /** @see Erp#registerImportedProduct(String, int, int, String, String, double) */
  public int registerImportedProduct(String name, int basePrice, 
    int baseDeliveryTime, String categoryName, String country, double tariff) 
  throws UnknownCategoryException, IllegalArgumentException {
    int id = _erp.registerImportedProduct(name, basePrice, 
      baseDeliveryTime, categoryName, country, tariff);
    _changed = true;
    return id;
  }

  /**
   * Retrieves or creates a shopping basket for a client at a given company,
   * marking the application state as modified if a new basket is created.
   *
   * @param clientEmail email of the client
   * @param companyId identifier of the company
   * @return the client's basket for that company
   * @throws UnknownClientByEmailException if no client matches the email
   * @throws UnknownCompanyByIdException if no company matches the identifier
   */
  public Basket getOrCreateBasket(String clientEmail, int companyId)
    throws UnknownClientByEmailException, UnknownCompanyByIdException {
    
    if (!_erp.hasBasket(clientEmail, companyId)) {
      _changed = true;
    }
    
    return _erp.getOrCreateBasket(clientEmail, companyId);
  }

  // UPDATERS

  /** @see Erp#updateStock(int, int, int, double) */
  public void updateStock(int companyId, int productId, int delta, double multiplier)
  throws InvalidPriceMultiplierException, InvalidStockChangingException, 
      InvalidStockCreatingException, UnknownCompanyByIdException, 
      UnknownProductByIdException {
    _erp.updateStock(companyId, productId, delta, multiplier);
    _changed = true;
  }

    /** @see Erp#advanceDate(int) */
  public void advanceDate(int numberOfDays) {
    if (_erp.advanceDate(numberOfDays))
      _changed = true;
  }

  // GETTERS FOR COMMANDS

  /** @return all registered companies */
  public List<Company> getCompanies() {
    return _erp.getCompanies();
  }

  /** @see Erp#getCompanyById(int) */
  public Company getCompanyById(int id) 
  throws UnknownCompanyByIdException {
    return _erp.getCompanyById(id);
  }

  /** @see Erp#getCompanyProducts(int) */
  public List<InventoryItemDetails> getCompanyProducts(int id) 
  throws UnknownCompanyByIdException {
    return _erp.getCompanyProducts(id);
  }

  /** @see Erp#getClientByEmail(String) */
  public Client getClientByEmail(String email) 
  throws UnknownClientByEmailException {
    return _erp.getClientByEmail(email);
  }

  /** @return all registered clients */
  public Collection<Client> getClients() {
    return _erp.getClients();
  }

  /** @return all registered products */
  public List<Product> getProducts() {
    return _erp.getProducts();
  }

  /** @return the system state change flag */
  public boolean hasChanged() {
    return _changed;
  }

  /** @see Erp#getDate() */
  public int getDate() {
    return _erp.getDate();
  }

  /**
   * Searches registered products based on a criterion and search term.
   *
   * @param criterion search criterion (e.g. NOME, CATEGORIA, ORIGEM)
   * @param term search term to match against
   * @return list of matching products
   * @throws UnknownSearchCriterionException if the criterion is not recognized
   */
  public List<Product> searchProducts(String criterion, String term)
  throws UnknownSearchCriterionException {
    return _erp.searchProducts(criterion, term);
  }

  /**
   * Checks whether a search criterion is supported by the ERP core.
   *
   * @param criterion criterion name to verify
   * @return {@code true} if supported, {@code false} otherwise
   */
  public boolean checkCriterion(String criterion) {
    return _erp.checkCriterion(criterion);
  }

  /** @return array of available search criteria */
  public String[] getSearchCriteria() {
    return _erp.getSearchCriteria();
  }

  public String[] getProductTypes() {
    return _erp.getProductTypes();
  }

  public String[] getCategories() {
    return _erp.getCategories();
  }

  /** @see Erp#getProductById(int) */
  public Product getProductById(int id) throws UnknownProductByIdException {
    return _erp.getProductById(id);
  }

  /** @return true if there is associated a save file, false if not */
  public boolean hasAssociatedFile() {
    return _saveFile != null && !_saveFile.isEmpty();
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
    if (_saveFile == null || _saveFile.isEmpty()) {
      throw new MissingFileAssociationException();
    }

    saveAs(_saveFile);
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
  public void saveAs(String filename) 
  throws MissingFileAssociationException, IOException {
    if (filename == null || filename.isEmpty())
      throw new MissingFileAssociationException();

    try (ObjectOutputStream oos = new ObjectOutputStream(
        new BufferedOutputStream(new FileOutputStream(filename)))) {

      oos.writeObject(_erp);
      _saveFile = filename;
      _changed = false;
      
    }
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
    try (ObjectInputStream ois = new ObjectInputStream(
          new BufferedInputStream(new FileInputStream(filename)))) {
    _erp = (Erp) ois.readObject();
    _saveFile = filename;
    _changed = false;
  } catch (IOException | ClassNotFoundException e) {
    throw new UnavailableFileException(filename);
  }
  }

  /**
   * Read text input file and initializes the current application (which should be empty)
   * with the domain entities representeed in the import file.
   *
   * @param filename name of the text input file
   * @throws ImportFileException if some error happens during the processing of the
   * import file.
   **/
  public void importFile(String filename) throws ImportFileException {
    try {
      if (filename != null && !filename.isEmpty()) {
        _erp.importFile(this, filename);
      }
    } catch (IOException | UnrecognizedEntryException e) {
      throw new ImportFileException(filename, e);
    }
  }
}
