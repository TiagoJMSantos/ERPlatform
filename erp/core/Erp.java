package erp.core;

import erp.core.exception.*;
import erp.core.client.*;
import erp.core.company.*;
import erp.core.product.*;
import erp.core.purchase.*;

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

  private int date;

  // Company Data Structure & Structure for name to facilitate search by name
  private NavigableMap<Integer, Company> _companies;
  private Map<String, Company> _companiesByName;
  // Client Data Structure
  private Map<String, Client> _clients; // Clients by Email
  private NavigableSet<Client> _clientsByName;  
  // Products Data Structure & Structures to facilitate search by different filters
  private NavigableMap<Integer, Product> _products;

  // VERIFICAR SE É O TIPO DE ESTRUTURA A MANTER!!!

  private Map<String, Product> _productsByName;
  private Map<Category, NavigableMap<Integer, Product>> _productsByCategory;
  private Map<String, NavigableMap<Integer, Product>> _productsByOrigin;
  // Purchase Data Structure
  private NavigableMap<Integer, Purchase> _purchases;
  // Category Data Structure
  // private Collection<TransportModality> _modalities;
  // private Collection<Service> _services;
  // private Collection<BuyStrategy> _strategies;
  // private Collection<ProductSearchCriterion> _searchCriterion;
  // private ChangeTracker _changeTracker;
  // private TimeManager _timeManager;


  public Erp() {
    this._nextCompanyId = 1;
    this._nextProductId = 1;
    this._nextPurchaseId = 1;

    this._companies = new TreeMap<>();
    this._companiesByName = new HashMap<>();

    this._clients = new HashMap<>();
    this._clientsByName = new TreeSet<>(Comparator
      .comparing(Client::getClientsName, String.CASE_INSENSITIVE_ORDER)
      .thenComparing(Client::getClientsEmail, String.CASE_INSENSITIVE_ORDER)
    );

    this._products = new TreeMap<>();
    this._productsByName = new HashMap<>();
    this._productsByCategory = new HashMap<>();
    this._productsByOrigin = new HashMap<>();

    this._purchases = new TreeMap<>();
  }

  // Register methods

  /**
   * Registers the Company in the ERP platform
   * @param name
   * @return Id
  
  */
  public int registerCompany(String name) throws DuplicateCompanyException {
    String nameLower = name.trim().toLowerCase(Locale.ROOT);

    if (_companiesByName.containsKey(nameLower)) {
      throw new DuplicateCompanyException(name);
    }
    
    Company newCompany = new Company(_nextCompanyId, name);
    _companies.put(_nextCompanyId, newCompany);
    _companiesByName.put(nameLower, newCompany);
    _nextCompanyId++;  

    return _nextCompanyId - 1;
  }

  /**
   * 
   * @param name
   * @param email
   * @return
   */
  /**
   * Registers a client identified by a case-insensitive email address.
   *
   * @param name client's display name
   * @param email client's email address
   * @throws DuplicateClientException if the email is already registered
   */
  public void registerClient(String name, String email) throws DuplicateClientException {
    String clientEmail = email.trim().toLowerCase(Locale.ROOT);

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
   */
  public int registerNationalProduct(String name, int basePrice, int baseDeliveryTime, String categoryName)
  throws UnknownCategoryException {  
    String nameString = name.trim().toLowerCase(Locale.ROOT);  
    if (!_productsByName.containsKey(nameString)) {
      Category category = Category.fromString(categoryName);

      NationalProduct newNationalProduct = new NationalProduct(_nextProductId, name, basePrice, baseDeliveryTime, category);

      _products.put(_nextProductId, newNationalProduct);
      _productsByName.put(nameString, newNationalProduct);

      NavigableMap<Integer, Product> innerMap = _productsByCategory.get(category);
      if (innerMap == null) {
        innerMap = new TreeMap<>();
        _productsByCategory.put(category, innerMap);
      }
      innerMap.put(_nextProductId, newNationalProduct);

      _nextProductId++;
      return _nextProductId - 1;
    }
    return -1;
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
   */
  public int registerImportedProduct(String name, int basePrice, int baseDeliveryTime, 
    String categoryName, String country, double tariff) 
    throws UnknownCategoryException {
      String nameString = name.trim().toLowerCase(Locale.ROOT);  

      if (!_productsByName.containsKey(nameString)) {
        Category category = Category.fromString(categoryName);

        ImportedProduct newImportedProduct = new ImportedProduct(_nextProductId, name, basePrice, 
              baseDeliveryTime, category, country, tariff);
  
        _products.put(_nextProductId, newImportedProduct);
        _productsByName.put(nameString, newImportedProduct);
  
        NavigableMap<Integer, Product> innerMap = _productsByCategory.get(category);
        if (innerMap == null) {
          innerMap = new TreeMap<>();
          _productsByCategory.put(category, innerMap);
        }
        innerMap.put(_nextProductId, newImportedProduct);
  
        NavigableMap<Integer, Product> innerMapOrigin = _productsByOrigin.get(country);
        if (innerMapOrigin == null) {
          innerMapOrigin = new TreeMap<>();
          _productsByOrigin.put(country, innerMapOrigin);
        }
        innerMapOrigin.put(_nextProductId, newImportedProduct);

        _nextProductId++;
        return _nextProductId - 1;
      }
      return -1;
  }



  /** Registers a completed purchase in the ERP state. @param purchase purchase to register */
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
    Purchase newPurchase = new Purchase(_nextPurchaseId, date, client, company);
    return newPurchase;
  }

  /**
   * 
   * @param companyId
   * @param productId
   * @param delta
   * @param multiplier
   * @throws InvalidPriceMultiplierException
   * @throws InvalidStockChangingException
   * @throws InvalidStockCreatingException
   * @throws UnknownCompanyByIdException
   * @throws UnknownProductByIdException
   */
  public void updateStock(int companyId, int productId, int delta, double multiplier) 
  throws InvalidPriceMultiplierException, InvalidStockChangingException, 
      InvalidStockCreatingException, UnknownCompanyByIdException, 
      UnknownProductByIdException  {

    Company company = this.getCompanyById(companyId);
    Product product = this.getProductById(productId);

    company.changeProductDetails(product, delta, multiplier);

  }

  // Getter Methods
  /** @return companies ordered by their identifiers */
  public List<Company> getCompanies() {
    List<Company> companies = new ArrayList<>(_companies.values());
    return Collections.unmodifiableList(companies);
  }

  /** @return products ordered by their identifiers */
  public List<Product> getProducts() {
    List<Product> products = new ArrayList<>(_products.values());
    return Collections.unmodifiableList(products);
  }

  /** @return all registered clients */
  public Collection<Client> getClients() {
    return Collections.unmodifiableCollection(_clientsByName);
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
  public Client getClientByEmail(String email) throws UnknownClientByEmailException {
    Client client = _clients.get(email.trim().toLowerCase(Locale.ROOT));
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
   * 
   * @param filename name of the text input file to process
   * @throws UnrecognizedEntryException if some entry is not correct
   * @throws IOException if there is an IO erro while processing the text file
   **/
  void importFile(ErpManager erpManager, String filename) throws UnrecognizedEntryException, IOException
                       /* FIXME maybe other exceptions */ {
    Parser parser = new Parser(erpManager);
    parser.parseFile(filename);
  }
}
