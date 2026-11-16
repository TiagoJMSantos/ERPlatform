package erp.core;

import erp.core.exception.*;
import erp.core.client.*;
import erp.core.company.*;
import erp.core.product.*;
import erp.core.purchase.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.HashMap;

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
  private Map<String, Client> _clients;
  // Products Data Structure & Structures to facilitate search by different filters
  private NavigableMap<Integer, Product> _products;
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
  public void registerClient(String name, String email) throws DuplicateClientException {
    String clientEmail = email.trim().toLowerCase(Locale.ROOT);

    if (_clients.containsKey(clientEmail)) {
      throw new DuplicateClientException(clientEmail);
    }

    Client newClient = new Client(email, name);

    _clients.put(clientEmail, newClient);
  }

  /**
   * 
   * @param name
   * @param basePrice
   * @param baseDeliveryTime
   * @param category
   * @return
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
   * 
   * @param name
   * @param basePrice
   * @param baseDeliveryTime
   * @param internationalDeliveryTime
   * @param category
   * @param country
   * @param tariff
   * @return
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



  /**
   * 
   * @param purchase
   */
  public void registerPurchase(Purchase purchase) {
    
  }

  // Creating methods

  /**
   * 
   * @param client
   * @param company
   * @return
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
  public List<Company> getCompanies() {
    List<Company> companies = new ArrayList<>(_companies.values());
    return Collections.unmodifiableList(companies);
  }

  public List<Product> getProducts() {
    List<Product> products = new ArrayList<>(_products.values());
    return Collections.unmodifiableList(products);
  }

  public List<Client> getClients() {
    List<Client> clients = new ArrayList<>(_clients.values());
    return Collections.unmodifiableList(clients);
  }

  public Company getCompanyById(int id) throws UnknownCompanyByIdException {
    Company company = _companies.get(id);
    if (company == null) {
      throw new UnknownCompanyByIdException("Unknown company: " + id);
    }
    return company;
  }
  
  public Product getProductById(int id) throws UnknownProductByIdException {
    Product product = _products.get(id);
    if (product == null) {
      throw new UnknownProductByIdException("Unknown product: " + id);
    }
    return product;
  }

  public Client getClientByEmail(String email) throws UnknownClientByEmailException {
    Client client = _clients.get(email.trim().toLowerCase(Locale.ROOT));
    if (client == null) {
        throw new UnknownClientByEmailException(email);
    }
    return client;
  }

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
