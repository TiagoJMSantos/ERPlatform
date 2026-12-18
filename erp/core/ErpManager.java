package erp.core;

import erp.core.client.Client;
import erp.core.company.Company;
import erp.core.company.InventoryItemDetails;
import erp.core.exception.DuplicateClientException;
import erp.core.exception.ImportFileException;
import erp.core.exception.InsufficientInventoryException;
import erp.core.exception.InvalidPriceMultiplierException;
import erp.core.exception.InvalidStockChangingException;
import erp.core.exception.InvalidStockCreatingException;
import erp.core.exception.MissingFileAssociationException;
import erp.core.exception.ProductNotInBasketException;
import erp.core.exception.ProductNotSuppliedByCompanyException;
import erp.core.exception.UnavailableFileException;
import erp.core.exception.UnknownCategoryException;
import erp.core.exception.UnknownClientByEmailException;
import erp.core.exception.UnknownCompanyByIdException;
import erp.core.exception.UnknownProductByIdException;
import erp.core.exception.UnknownPurchaseByIdException;
import erp.core.exception.UnknownSearchCriterionException;
import erp.core.exception.UnrecognizedEntryException;
import erp.core.notification.NotificationDelivery;
import erp.core.product.Product;
import erp.core.purchase.Purchase;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * The façade of the ERP core: the single entry point through which the
 * application interacts with the domain.
 */
public class ErpManager implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private Erp _erp = new Erp();
  private boolean _changed = false;
  private String _saveFile = null;

  /** Registers a company and returns its identifier. */
  public int registerCompany(String name) throws IllegalArgumentException {
    int id = _erp.registerCompany(name);
    _changed = true;
    return id;
  }

  /** Registers a client identified by email. */
  public void registerClient(String name, String email)
      throws DuplicateClientException, IllegalArgumentException {
    _erp.registerClient(name, email);
    _changed = true;
  }

  /** Registers a national product and returns its identifier. */
  public int registerNationalProduct(
      String name, int basePrice, int baseDeliveryTime, String categoryName)
      throws UnknownCategoryException, IllegalArgumentException {
    int id = _erp.registerNationalProduct(name, basePrice, baseDeliveryTime, categoryName);
    _changed = true;
    return id;
  }

  /** Registers an imported product and returns its identifier. */
  public int registerImportedProduct(String name, int basePrice, int baseDeliveryTime,
      String categoryName, String country, double tariff)
      throws UnknownCategoryException, IllegalArgumentException {
    int id = _erp.registerImportedProduct(
        name, basePrice, baseDeliveryTime, categoryName, country, tariff);
    _changed = true;
    return id;
  }

  /** Registers a transport modality rate. */
  public void registerShippingRate(String modality, int cost, int days) {
    _erp.config().registerShippingRate(modality, cost, days);
    _changed = true;
  }

  /** Retrieves or creates a client's shopping basket for a company. */
  public Basket getOrCreateBasket(String clientEmail, int companyId)
      throws UnknownClientByEmailException, UnknownCompanyByIdException {
    if (!_erp.hasBasket(clientEmail, companyId)) {
      _changed = true;
    }
    return _erp.getOrCreateBasket(clientEmail, companyId);
  }

  /** Updates a product quantity inside a basket. */
  public int changeBasketProduct(Basket basket, int productId, int amount)
      throws UnknownProductByIdException, ProductNotSuppliedByCompanyException,
          ProductNotInBasketException, InsufficientInventoryException {
    int quantity = basket.updateProduct(_erp.getProductById(productId), amount);
    _changed = true;
    return quantity;
  }

  /** Sets the order split strategy on a basket. */
  public void setBasketSplitStrategy(Basket basket, String strategy) {
    basket.setSplitStrategy(_erp.config().getSplitStrategy(strategy));
    _changed = true;
  }

  /** Sets the transport modality on a basket. */
  public void setBasketModality(Basket basket, String modality) {
    basket.setShippingRate(_erp.config().getShippingRate(modality));
    _changed = true;
  }

  /** Appends an additional service to a basket. */
  public void addBasketExtraService(Basket basket, String service) {
    basket.addExtraService(_erp.config().getExtraService(service));
    _changed = true;
  }

  /** Atomically converts a basket into a purchase at the current date. */
  public Purchase checkoutBasket(Basket basket) throws InsufficientInventoryException {
    Purchase purchase = _erp.checkoutBasket(basket);
    _changed = true;
    return purchase;
  }

  /** Updates stock and price multiplier for a company's product. */
  public void updateStock(int companyId, int productId, int delta, double multiplier)
      throws InvalidPriceMultiplierException, InvalidStockChangingException,
          InvalidStockCreatingException, UnknownCompanyByIdException,
          UnknownProductByIdException {
    _erp.updateStock(companyId, productId, delta, multiplier);
    _changed = true;
  }

  /** Advances the system date by the given number of positive days. */
  public void advanceDate(int numberOfDays) {
    if (_erp.advanceDate(numberOfDays)) {
      _changed = true;
    }
  }

  /** Returns and clears pending notifications for a client.
   * @param email client's email address
   * @return pending notifications in delivery order
   * @throws UnknownClientByEmailException if client does not exist */
  public List<Notification> consumeClientNotifications(String email)
      throws UnknownClientByEmailException {
    List<Notification> notifications = _erp.consumeClientNotifications(email);
    if (!notifications.isEmpty()) {
      _changed = true;
    }
    return notifications;
  }

  /** Configures a custom notification delivery mechanism for a client.
   * @param email client's email address
   * @param delivery notification delivery strategy
   * @throws UnknownClientByEmailException if client does not exist */
  public void setClientNotificationDelivery(String email, NotificationDelivery delivery)
      throws UnknownClientByEmailException {
    _erp.setClientNotificationDelivery(email, delivery);
    _changed = true;
  }

  /** @return all registered companies */
  public List<Company> getCompanies() {
    return _erp.getCompanies();
  }

  /** @return company with the given identifier */
  public Company getCompanyById(int id) throws UnknownCompanyByIdException {
    return _erp.getCompanyById(id);
  }

  /** @return positive-stock inventory details supplied by a company */
  public List<InventoryItemDetails> getCompanyProducts(int id)
      throws UnknownCompanyByIdException {
    return _erp.getCompanyProducts(id);
  }

  /** @return clients that finalized purchases at a company, ordered by email */
  public Collection<Client> getCompanyClients(int id) throws UnknownCompanyByIdException {
    return _erp.getCompanyClients(id);
  }

  /** @return client registered with the given email */
  public Client getClientByEmail(String email) throws UnknownClientByEmailException {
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

  /** @return product with the given identifier */
  public Product getProductById(int id) throws UnknownProductByIdException {
    return _erp.getProductById(id);
  }

  /** @return purchase with the given identifier */
  public Purchase getPurchaseById(int id) throws UnknownPurchaseByIdException {
    return _erp.getPurchaseById(id);
  }

  /** @return all finalized purchases ordered by identifier */
  public List<Purchase> getPurchases() {
    return _erp.getPurchases();
  }

  /** @return whether the system state has unsaved modifications */
  public boolean hasChanged() {
    return _changed;
  }

  /** @return current system date */
  public int getDate() {
    return _erp.getDate();
  }

  /** Searches products matching a criterion and term. */
  public List<Product> searchProducts(String criterion, String term)
      throws UnknownSearchCriterionException {
    return _erp.searchProducts(criterion, term);
  }

  /** Returns available search criteria keys.
   * @return available search criteria keys */
  public String[] getSearchCriteria() {
    return _erp.config().getSearchCriteria();
  }

  /** @return supported product type names */
  public String[] getProductTypes() {
    return _erp.config().getProductTypes();
  }

  /** @return supported category labels */
  public String[] getCategories() {
    return _erp.config().getCategories();
  }

  /** @return {@code true} if at least one transport modality exists */
  public boolean hasShippingRates() {
    return _erp.config().hasShippingRates();
  }

  /** @return available transport modality keys */
  public List<String> getShippingModalities() {
    return _erp.config().getShippingModalities();
  }

  /** @return available split strategy keys */
  public List<String> getSplitStrategies() {
    return _erp.config().getSplitStrategies();
  }

  /** @return available extra service keys */
  public List<String> getExtraServices() {
    return _erp.config().getExtraServices();
  }

  /** @return {@code true} if there is an associated save file */
  public boolean hasAssociatedFile() {
    return _saveFile != null && !_saveFile.isEmpty();
  }

  /** Saves the serialized application state into the associated file. */
  public void save() throws MissingFileAssociationException, IOException {
    if (!hasAssociatedFile()) {
      throw new MissingFileAssociationException();
    }
    saveAs(_saveFile);
  }

  /** Saves the serialized application state into the specified file. */
  public void saveAs(String filename) throws MissingFileAssociationException, IOException {
    if (filename == null || filename.isEmpty()) {
      throw new MissingFileAssociationException();
    }
    try (ObjectOutputStream oos = new ObjectOutputStream(
        new BufferedOutputStream(new FileOutputStream(filename)))) {
      oos.writeObject(_erp);
      _saveFile = filename;
      _changed = false;
    }
  }

  /** Loads the previously serialized application state from disk. */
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

  /** Reads a UTF-8 text import file and populates the application state. */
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
