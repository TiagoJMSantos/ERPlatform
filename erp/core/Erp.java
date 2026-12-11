package erp.core;

import erp.core.exception.*;
import erp.core.client.*;
import erp.core.company.*;
import erp.core.product.*;
import erp.core.purchase.*;
import erp.core.SearchCriterion.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.HashMap;
import java.util.Comparator;

import java.io.IOException;
import java.io.Serializable;


/**
 * The whole ERP system: holds all the state and the domain logic.
 */
class Erp implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private int _nextCompanyId;
  private int _nextProductId;
  private int _nextPurchaseId;

  private int _date;

  // Company Data Structure & Structure for name to facilitate search by name
  private NavigableMap<Integer, Company> _companies; // (CompanyID, Company)
  private Map<String, Company> _companiesByName;
  // Client Data Structure
  private Map<String, Client> _clients; // Clients by Email
  private NavigableSet<Client> _clientsByName;
  // Products Data Structure (ProductID, Product)
  private NavigableMap<Integer, Product> _products;
  // Purchase Data Structure
  private NavigableMap<Integer, Purchase> _purchases; // (PurchaseID, Purchase)
  private Map<String, ProductSearchCriterion> _searchCriteria; // (Term, SearchCriterion)

  /**
   * Constructs a new ERP system instance with empty entity registries,
   * default search criteria, and the initial current date set to 1.
   */
  public Erp() {
    this._nextCompanyId = 1;
    this._nextProductId = 1;
    this._nextPurchaseId = 1;

    this._companies = new TreeMap<>();
    this._companiesByName = new HashMap<>();

    this._clients = new HashMap<>();
    this._clientsByName = new TreeSet<>();

    this._products = new TreeMap<>();

    this._purchases = new TreeMap<>();

    this._date = 1;

    _searchCriteria = new HashMap<>();

    _searchCriteria.put("NOME", new NameSearchCriterion());
    _searchCriteria.put("CATEGORIA", new CategorySearchCriterion());
    _searchCriteria.put("ORIGEM", new OriginSearchCriterion());

  }

  // Register methods

  /**
   * Registers a company in the ERP platform.
   *
   * @param name company name
   * @return assigned company identifier
   * @throws IllegalArgumentException if the company name is empty
   */
  public int registerCompany(String name) throws IllegalArgumentException {
    String nameLower = name.trim();

    if (name == null || name.trim().isEmpty())
      throw new IllegalArgumentException("Company name given by user is not valid for registration");
    
    Company newCompany = new Company(_nextCompanyId, name);
    _companies.put(_nextCompanyId, newCompany);
    _companiesByName.put(nameLower, newCompany);
    _nextCompanyId++;  

    return _nextCompanyId - 1;
  }

  /**
   * Registers a client identified by a case-insensitive email address.
   *
   * @param name client's display name
   * @param email client's email address
   * @throws DuplicateClientException if the email is already registered
   * @throws IllegalArgumentException if the client name or email is empty
   */
  public void registerClient(String name, String email) 
  throws DuplicateClientException, IllegalArgumentException {
    String clientEmail = email.trim().toLowerCase(Locale.ROOT);

    if(name.trim().isEmpty() || clientEmail.isEmpty())
      throw new IllegalArgumentException("Given arguments are invalid to use to register the Client in the System");

    if (_clients.containsKey(clientEmail)) {
      throw new DuplicateClientException(clientEmail);
    }

    Client newClient = new Client(email, name);

    _clients.put(clientEmail, newClient);
    _clientsByName.add(newClient);
  }

  /**
   * Registers a national product.
   *
   * @param name product name
   * @param basePrice product base price
   * @param baseDeliveryTime base delivery time in days
   * @param categoryName product category name
   * @return assigned product identifier, or {@code -1} when the name exists
   * @throws UnknownCategoryException if the category is not recognized
   * @throws IllegalArgumentException if any argument is not valid
   */
  public int registerNationalProduct(String name, int basePrice,
  int baseDeliveryTime, String categoryName) 
  throws UnknownCategoryException, IllegalArgumentException {  

    if (name == null || name.trim().isEmpty() || basePrice <= 0 || baseDeliveryTime < 0) {
      throw new IllegalArgumentException("Invalid product attributes");
    }

    Category category = parseCategory(categoryName);
    NationalProduct product = new NationalProduct(_nextProductId, name, basePrice, baseDeliveryTime, category);
    
    _products.put(_nextProductId, product);

    return _nextProductId++;

  }
  
  /**
   * Registers an imported product.
   *
   * @param name product name
   * @param basePrice product base price
   * @param baseDeliveryTime base delivery time in days
   * @param categoryName product category name
   * @param country country of origin
   * @param tariff customs tariff percentage
   * @return assigned product identifier, or {@code -1} when the name exists
   * @throws UnknownCategoryException if the category is not recognized
   * @throws IllegalArgumentException if any argument is not valid
   */
  public int registerImportedProduct(String name, int basePrice, int baseDeliveryTime, 
  String categoryName, String country, double tariff) 
  throws UnknownCategoryException, IllegalArgumentException {

    if (name == null || name.trim().isEmpty() || basePrice <= 0 || baseDeliveryTime < 0
    || country == null || country.trim().isEmpty() || tariff < 0) {
      throw new IllegalArgumentException("Invalid imported product attributes");
    }

    Category category = parseCategory(categoryName);
    ImportedProduct product = new ImportedProduct(_nextProductId, name, 
      basePrice, baseDeliveryTime, category, country, tariff);

    _products.put(_nextProductId, product);

    return _nextProductId++;

  }

  /**
   * Registers a new search criterion in the ERP criteria map based on its key name
   * and the criterion implementation.
   *
   * @param key criterion key name (e.g., "NOME")
   * @param criterion the search criterion strategy instance
   * @throws DuplicateCriterionException if a criterion with the given key already exists
   */
  public void registerSearchCriterion(String key, 
  ProductSearchCriterion criterion)
  throws DuplicateCriterionException {
    if (!_searchCriteria.containsKey(key))
      throw new DuplicateCriterionException(key);
    _searchCriteria.put(key.trim().toUpperCase(), criterion);
  }

  /** Registers a completed purchase in the ERP state. 
   * @param purchase purchase to register */
  public void registerPurchase(Purchase purchase) {
    
  }

  // Creating methods

  /**
   * Creates a purchase dated with the ERP's current date.
   *
   * @param client purchasing client
   * @param company company receiving the order
   * @return newly created purchase
   */
  public Purchase createPurchase(Client client, Company company) {
    Purchase newPurchase = new Purchase(_nextPurchaseId, _date, client, company);
    return newPurchase;
  }

  /**
   * Updates or creates the stock and selling price multiplier of a product at a company.
   *
   * @param companyId company identifier
   * @param productId product identifier
   * @param delta quantity change (positive to add, negative to remove)
   * @param multiplier selling price multiplier
   * @throws InvalidPriceMultiplierException if the multiplier is negative
   * @throws InvalidStockChangingException if removing stock results in negative units
   * @throws InvalidStockCreatingException if initial stock is not positive
   * @throws UnknownCompanyByIdException if no company with the given identifier exists
   * @throws UnknownProductByIdException if no product with the given identifier exists
   */
  public void updateStock(int companyId, int productId, 
    int delta, double multiplier) 
  throws InvalidPriceMultiplierException, InvalidStockChangingException, 
      InvalidStockCreatingException, UnknownCompanyByIdException, 
      UnknownProductByIdException  {

    Company company = this.getCompanyById(companyId);
    Product product = this.getProductById(productId);

    company.changeProductDetails(product, delta, multiplier);

  }

  /**
   * Retrieves an existing basket or creates a new one for a client at a specific company.
   *
   * @param clientEmail email of the client
   * @param companyId identifier of the company
   * @return the existing or newly created basket
   * @throws UnknownClientByEmailException if no client is registered with the given email
   * @throws UnknownCompanyByIdException if no company is registered with the given identifier
   */
  public Basket getOrCreateBasket(String clientEmail, int companyId)
    throws UnknownClientByEmailException, UnknownCompanyByIdException {

    Client client = getClientByEmail(clientEmail);
    Company company = getCompanyById(companyId);

    return client.getOrCreateBasket(company);
  }

  /**
   * Checks whether a client already has an active basket at a specific company.
   *
   * @param clientEmail email of the client
   * @param companyId identifier of the company
   * @return {@code true} if the client already has a basket for the company, {@code false} otherwise
   * @throws UnknownClientByEmailException if no client is registered with the given email
   * @throws UnknownCompanyByIdException if no company is registered with the given identifier
   */
  public boolean hasBasket(String clientEmail, int companyId) 
    throws UnknownClientByEmailException, UnknownCompanyByIdException {
    
    Client client = getClientByEmail(clientEmail);
    Company company = getCompanyById(companyId);
    return client.hasBasket(company);
  }

  // Getter Methods

  /**
   * Returns all companies ordered by their identifiers.
   *
   * @return unmodifiable list of companies ordered by identifier
   */
  public List<Company> getCompanies() {
    List<Company> companies = new ArrayList<>(_companies.values());
    return Collections.unmodifiableList(companies);
  }

  /**
   * Returns all products ordered by their identifiers.
   *
   * @return unmodifiable list of products ordered by identifier
   */
  public List<Product> getProducts() {
    List<Product> products = new ArrayList<>(_products.values());
    return Collections.unmodifiableList(products);
  }

  /**
   * Returns all registered clients ordered by their display names.
   *
   * @return unmodifiable collection of registered clients
   */
  public Collection<Client> getClients() {
    return Collections.unmodifiableCollection(_clientsByName);
  }

  /**
   * Returns the current system date.
   *
   * @return the current system date
   */
  public int getDate() {
    return this._date;
  }

  /**
   * Returns a list of products matching the specified search criterion and term.
   *
   * @param criteria search criterion identifier (e.g., "NOME", "CATEGORIA", "ORIGEM")
   * @param term search term to match against
   * @return list of matching products
   * @throws UnknownSearchCriterionException if the criterion identifier is not recognized
   */
  public List<Product> searchProducts(String criteria,
    String term) throws UnknownSearchCriterionException {

    ProductSearchCriterion criterion = _searchCriteria.get(criteria);

    if (criterion == null)
      throw new UnknownSearchCriterionException(term);

    return _products.values().stream().filter(prod -> 
      criterion.matches(prod, term)).toList();

  }

  /**
   * Checks whether a given criterion is supported by the ERP system.
   *
   * @param criterion name of the search criterion
   * @return {@code true} if supported, {@code false} otherwise
   */
  public boolean checkCriterion(String criterion) {
    return criterion != null && _searchCriteria.containsKey(criterion);
  }

  /**
   * @return array of available search criteria names
   */
  public String[] getSearchCriteria() {
    return _searchCriteria.keySet().toArray(new String[0]);
  }

  public String[] getProductTypes() {
    return new String[] { "NACIONAL", "IMPORTADO" };
  }

  public String[] getCategories() {
    Category[] values = Category.values();
    String[] names = new String[values.length];
    for (int i = 0; i < values.length; i++) {
      names[i] = values[i].getLabel();
    }
    return names;
  }

  private Category parseCategory(String text) throws UnknownCategoryException {
    if (text != null) {
      String normalized = text.trim();
      for (Category c : Category.values()) {
        if (c.name().equalsIgnoreCase(normalized) || c.getLabel().equalsIgnoreCase(normalized)) {
          return c;
        }
      }
    }
    throw new UnknownCategoryException("Unknown Category: " + text);
  }

  /**
   * Finds a company by identifier.
   * @param id company identifier
   * @return matching company
   * @throws UnknownCompanyByIdException if no company has the identifier
   */
  public Company getCompanyById(int id) throws UnknownCompanyByIdException {
    Company company = _companies.get(id);
    if (company == null) {
      throw new UnknownCompanyByIdException("Unknown company: " + id);
    }
    return company;
  }
  
  /**
   * Finds a product by identifier.
   * @param id product identifier
   * @return matching product
   * @throws UnknownProductByIdException if no product has the identifier
   */
  public Product getProductById(int id) throws UnknownProductByIdException {
    Product product = _products.get(id);
    if (product == null) {
      throw new UnknownProductByIdException("Unknown product: " + id);
    }
    return product;
  }

  /**
   * Finds a client by case-insensitive email.
   * @param email client's email address  
   * @return matching client
   * @throws UnknownClientByEmailException if no client has the email
   */
  public Client getClientByEmail(String email) 
  throws UnknownClientByEmailException {
    Client client = _clients.get(email.trim());
    if (client == null) {
        throw new UnknownClientByEmailException(email);
    }
    return client;
  }

  /**
   * Returns the positive-stock products supplied by a company.
   * @param id company identifier
   * @return company's available inventory details
   * @throws UnknownCompanyByIdException if no company has the identifier
   */
  public List<InventoryItemDetails> getCompanyProducts(int id) 
  throws UnknownCompanyByIdException {
    Company company = this.getCompanyById(id);
    List<InventoryItemDetails> items = new ArrayList<>(company.getInventoryDetails());
    return Collections.unmodifiableList(items);
  }

  /**
   * Read text input file at the beginning of the program and populates the
   * the state of this application with the domain entities represented in the text file.
   * Reads and parses a text file containing initial application data.
   * 
   * @param erpManager manager to receive the parsed entities
   * @param filename name of the text input file to process
   * @throws UnrecognizedEntryException if some entry is not correct
   * @throws IOException if there is an IO error while processing the text file
   **/
  void importFile(ErpManager erpManager, String filename) 
  throws UnrecognizedEntryException, IOException {
    Parser parser = new Parser(erpManager);
    parser.parseFile(filename);
  }

  /** Advance the system date by one day */
  private void advanceOneDay() {
    this._date++;
  }

  /**
   * Advance the system date by N days.
   * 
   * @param numberOfDays corresponds to the number of days to advance (must be
   * positive).
   * 
   * @return flag that indicates if the date was changed.
   */
  public boolean advanceDate(int numberOfDays) {
    if (numberOfDays <= 0)
      return false;
    
    for (int i = 0; i < numberOfDays; i++) {
      advanceOneDay();
    }
    
    return true;
  }
}
