package erp.core;

import erp.core.client.Client;
import erp.core.company.Company;
import erp.core.company.InventoryItemDetails;
import erp.core.exception.DuplicateClientException;
import erp.core.exception.InsufficientInventoryException;
import erp.core.exception.InvalidPriceMultiplierException;
import erp.core.exception.InvalidStockChangingException;
import erp.core.exception.InvalidStockCreatingException;
import erp.core.exception.UnknownCategoryException;
import erp.core.exception.UnknownClientByEmailException;
import erp.core.exception.UnknownCompanyByIdException;
import erp.core.exception.UnknownProductByIdException;
import erp.core.exception.UnknownPurchaseByIdException;
import erp.core.exception.UnknownSearchCriterionException;
import erp.core.exception.UnrecognizedEntryException;
import erp.core.notification.NotificationDelivery;
import erp.core.product.Category;
import erp.core.product.ImportedProduct;
import erp.core.product.NationalProduct;
import erp.core.product.Product;
import erp.core.purchase.Order;
import erp.core.purchase.Purchase;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

/** The whole ERP system: holds all the state and the domain logic. */
@SuppressWarnings("serial")
class Erp implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private int _nextPurchaseId = 1;
  private final Date _date = new Date();
  private final ErpCatalog _catalog = new ErpCatalog();
  private final ErpConfiguration _config = new ErpConfiguration();
  private final NavigableMap<Integer, Purchase> _purchases = new TreeMap<>();

  /** Constructs a new ERP system instance initialized on day 1. */
  public Erp() {
  }

  /** Returns the extensible configuration registry.
   * @return configuration registry instance */
  ErpConfiguration config() {
    return _config;
  }

  /** Registers a company in the ERP platform.
   * @param name company name
   * @return assigned company identifier
   * @throws IllegalArgumentException if name is null or blank */
  public int registerCompany(String name) throws IllegalArgumentException {
    return _catalog.registerCompany(name);
  }

  /** Registers a client identified by a case-insensitive email address.
   * @param name client's display name
   * @param email client's email address
   * @throws DuplicateClientException if email is already registered
   * @throws IllegalArgumentException if name or email is null or blank */
  public void registerClient(String name, String email)
      throws DuplicateClientException, IllegalArgumentException {
    _catalog.registerClient(name, email);
  }

  /** Registers a national product.
   * @param name product name
   * @param basePrice base price
   * @param baseDeliveryTime base delivery delay in days
   * @param categoryName category name
   * @return assigned product identifier
   * @throws UnknownCategoryException if category is unknown
   * @throws IllegalArgumentException if any argument is invalid */
  public int registerNationalProduct(String name, int basePrice, int baseDeliveryTime,
      String categoryName) throws UnknownCategoryException, IllegalArgumentException {
    if (name == null || name.trim().isEmpty() || basePrice <= 0 || baseDeliveryTime < 0) {
      throw new IllegalArgumentException("Invalid product attributes");
    }
    int id = _catalog.nextProductId();
    _catalog.addProduct(
        new NationalProduct(id, name, basePrice, baseDeliveryTime, _config.parseCategory(categoryName)));
    return id;
  }

  /** Registers an imported product.
   * @param name product name
   * @param basePrice base price
   * @param baseDeliveryTime base delivery delay in days
   * @param categoryName category name
   * @param country origin country
   * @param tariff customs tariff percentage
   * @return assigned product identifier
   * @throws UnknownCategoryException if category is unknown
   * @throws IllegalArgumentException if any argument is invalid */
  public int registerImportedProduct(String name, int basePrice, int baseDeliveryTime,
      String categoryName, String country, double tariff)
      throws UnknownCategoryException, IllegalArgumentException {
    if (name == null || name.trim().isEmpty() || basePrice <= 0 || baseDeliveryTime < 0
        || country == null || country.trim().isEmpty() || tariff < 0) {
      throw new IllegalArgumentException("Invalid imported product attributes");
    }
    int id = _catalog.nextProductId();
    Category category = _config.parseCategory(categoryName);
    _catalog.addProduct(
        new ImportedProduct(id, name, basePrice, baseDeliveryTime, category, country, tariff));
    return id;
  }

  /** Updates or creates stock and price multiplier for a product at a company.
   * @param companyId company identifier
   * @param productId product identifier
   * @param delta stock change delta
   * @param multiplier selling-price multiplier
   * @throws InvalidPriceMultiplierException if multiplier is not positive
   * @throws InvalidStockChangingException if resulting stock becomes negative
   * @throws InvalidStockCreatingException if new stock is not positive
   * @throws UnknownCompanyByIdException if company does not exist
   * @throws UnknownProductByIdException if product does not exist */
  public void updateStock(int companyId, int productId, int delta, double multiplier)
      throws InvalidPriceMultiplierException, InvalidStockChangingException,
          InvalidStockCreatingException, UnknownCompanyByIdException,
          UnknownProductByIdException {
    _catalog.updateStock(companyId, productId, delta, multiplier);
  }

  /** Retrieves an existing basket or creates one for a client at a company.
   * @param email client's email address
   * @param companyId company identifier
   * @return existing or newly created basket
   * @throws UnknownClientByEmailException if client does not exist
   * @throws UnknownCompanyByIdException if company does not exist */
  public Basket getOrCreateBasket(String email, int companyId)
      throws UnknownClientByEmailException, UnknownCompanyByIdException {
    return getClientByEmail(email)
        .getOrCreateBasket(getCompanyById(companyId), _config.getDefaultSplitStrategy());
  }

  /** Checks whether a client already owns a basket at a company.
   * @param email client's email address
   * @param companyId company identifier
   * @return {@code true} if the basket already exists
   * @throws UnknownClientByEmailException if client does not exist
   * @throws UnknownCompanyByIdException if company does not exist */
  public boolean hasBasket(String email, int companyId)
      throws UnknownClientByEmailException, UnknownCompanyByIdException {
    return getClientByEmail(email).hasBasket(getCompanyById(companyId));
  }

  /** Converts a basket into a registered purchase at the current date.
   * @param basket target basket
   * @return finalized purchase
   * @throws InsufficientInventoryException if any product lacks sufficient stock */
  public Purchase checkoutBasket(Basket basket) throws InsufficientInventoryException {
    Purchase purchase = basket.checkout(_date.currentDate(), _nextPurchaseId);
    _nextPurchaseId++;
    _purchases.put(purchase.getPurchaseId(), purchase);
    return purchase;
  }

  /** Returns all registered companies ordered by id.
   * @return unmodifiable list of companies */
  public List<Company> getCompanies() { return _catalog.getCompanies(); }

  /** Returns all registered products ordered by id.
   * @return unmodifiable list of products */
  public List<Product> getProducts() { return _catalog.getProducts(); }

  /** Returns all registered clients ordered by name.
   * @return unmodifiable collection of clients */
  public Collection<Client> getClients() { return _catalog.getClients(); }

  /** Returns all completed purchases ordered by id.
   * @return unmodifiable list of purchases */
  public List<Purchase> getPurchases() {
    return Collections.unmodifiableList(new ArrayList<>(_purchases.values()));
  }

  /** Returns the current system date.
   * @return current day */
  public int getDate() { return _date.currentDate(); }

  /** Returns available search criteria keys.
   * @return array of criterion keys */
  public String[] getSearchCriteria() { return _config.getSearchCriteria(); }

  /** Returns supported product type keys.
   * @return array of product types */
  public String[] getProductTypes() { return _config.getProductTypes(); }

  /** Returns supported category labels.
   * @return array of category labels */
  public String[] getCategories() { return _config.getCategories(); }

  /** Searches products matching a criterion and term, ordered by product identifier.
   * @param criteria search criterion key
   * @param term search term
   * @return list of matching products
   * @throws UnknownSearchCriterionException if criterion key is unrecognized */
  public List<Product> searchProducts(String criteria, String term)
      throws UnknownSearchCriterionException {
    var criterion = _config.getCriterion(criteria);
    if (criterion == null) {
      throw new UnknownSearchCriterionException(criteria);
    }
    return _catalog.searchProducts(criterion, term);
  }

  /** Finds a company by identifier.
   * @param id company identifier
   * @return matching company
   * @throws UnknownCompanyByIdException if not found */
  public Company getCompanyById(int id) throws UnknownCompanyByIdException {
    return _catalog.getCompanyById(id);
  }

  /** Finds a product by identifier.
   * @param id product identifier
   * @return matching product
   * @throws UnknownProductByIdException if not found */
  public Product getProductById(int id) throws UnknownProductByIdException {
    return _catalog.getProductById(id);
  }

  /** Finds a client by case-insensitive email.
   * @param email client's email address
   * @return matching client
   * @throws UnknownClientByEmailException if not found */
  public Client getClientByEmail(String email) throws UnknownClientByEmailException {
    return _catalog.getClientByEmail(email);
  }

  /** Finds a purchase by identifier.
   * @param id purchase identifier
   * @return matching purchase
   * @throws UnknownPurchaseByIdException if not found */
  public Purchase getPurchaseById(int id) throws UnknownPurchaseByIdException {
    Purchase purchase = _purchases.get(id);
    if (purchase == null) {
      throw new UnknownPurchaseByIdException(id);
    }
    return purchase;
  }

  /** Returns positive-stock products supplied by a company.
   * @param id company identifier
   * @return unmodifiable list of inventory details
   * @throws UnknownCompanyByIdException if company does not exist */
  public List<InventoryItemDetails> getCompanyProducts(int id) throws UnknownCompanyByIdException {
    return _catalog.getCompanyProducts(id);
  }

  /** Returns clients that finalized purchases at a company, ordered by email.
   * @param id company identifier
   * @return unmodifiable collection of interacted clients
   * @throws UnknownCompanyByIdException if company does not exist */
  public Collection<Client> getCompanyClients(int id) throws UnknownCompanyByIdException {
    return _catalog.getCompanyClients(id);
  }

  /** Retrieves and clears pending notifications for a client.
   * @param email client's email address
   * @return list of notifications in chronological delivery order
   * @throws UnknownClientByEmailException if client does not exist */
  public List<Notification> consumeClientNotifications(String email)
      throws UnknownClientByEmailException {
    return getClientByEmail(email).consumeNotifications();
  }

  /** Configures a custom notification delivery strategy for a client.
   * @param email client's email address
   * @param delivery notification delivery strategy
   * @throws UnknownClientByEmailException if client does not exist */
  public void setClientNotificationDelivery(String email, NotificationDelivery delivery)
      throws UnknownClientByEmailException {
    getClientByEmail(email).setNotificationDelivery(delivery);
  }

  /** Imports initial domain entities from a UTF-8 text file.
   * @param erpManager manager to receive parsed entities
   * @param filename input file path
   * @throws UnrecognizedEntryException if an entry cannot be parsed
   * @throws IOException if an I/O error occurs */
  void importFile(ErpManager erpManager, String filename)
      throws UnrecognizedEntryException, IOException {
    new Parser(erpManager).parseFile(filename);
  }

  private void advanceOneDay() {
    _date.advanceDate();
    int today = _date.currentDate();
    for (Purchase purchase : _purchases.values()) {
      for (Order order : purchase.getOrders()) {
        order.checkDeliveryStatus(today);
      }
    }
  }

  /** Advances the system date one day at a time, generating order notifications.
   * @param numberOfDays positive number of days to advance
   * @return {@code true} if the date changed */
  public boolean advanceDate(int numberOfDays) {
    if (numberOfDays <= 0) {
      return false;
    }
    for (int i = 0; i < numberOfDays; i++) {
      advanceOneDay();
    }
    return true;
  }
}
