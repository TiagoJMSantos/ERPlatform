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
  private Map<String, NavigableMap<Integer, Product>> _productsByCategory;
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
  public int registerCompany(String name) {
    String nameLower = name.trim().toLowerCase(Locale.ROOT);

    if (_companiesByName.containsKey(nameLower)) {
      return -1;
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
  public Client registerClient(String name, String email) {
    String clientEmail = email.trim().toLowerCase(Locale.ROOT);

    if (!_clients.containsKey(clientEmail)) {
      Client newClient = new Client(email, name);

      _clients.put(clientEmail, newClient);

      return newClient;
    }

    return null;
  }

  /**
   * 
   * @param name
   * @param basePrice
   * @param baseDeliveryTime
   * @param category
   * @return
   */
  public NationalProduct registerNationalProduct(String name, int basePrice, int baseDeliveryTime, String categoryName) {  
    String nameString = name.trim().toLowerCase(Locale.ROOT);  

    if (!_productsByName.containsKey(nameString)) {
      Category category = Category.fromString(categoryName);

      NationalProduct newNationalProduct = new NationalProduct(_nextProductId, name, basePrice, baseDeliveryTime, category);

      _products.put(_nextProductId, newNationalProduct);
      _productsByName.put(nameString, newNationalProduct);

      NavigableMap<Integer, Product> innerMap = _productsByCategory.get(categoryName);
      if (innerMap == null) {
        innerMap = new TreeMap<>();
        _productsByCategory.put(categoryName, innerMap);
      }
      innerMap.put(_nextProductId, newNationalProduct);

      _nextProductId++;
      return newNationalProduct;
    }

    return null;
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
  public ImportedProduct registerImportedProduct(String name, int basePrice, int baseDeliveryTime, 
    int internationalDeliveryTime, String categoryName, String country, double tariff) {
      String nameString = name.trim().toLowerCase(Locale.ROOT);  

      if (!_productsByName.containsKey(nameString)) {
        Category category = Category.fromString(categoryName);

        ImportedProduct newImportedProduct = new ImportedProduct(_nextProductId, nameString, basePrice, baseDeliveryTime, category, country, tariff, internationalDeliveryTime);
  
        _products.put(_nextProductId, newImportedProduct);
        _productsByName.put(nameString, newImportedProduct);
  
        NavigableMap<Integer, Product> innerMap = _productsByCategory.get(categoryName);
        if (innerMap == null) {
          innerMap = new TreeMap<>();
          _productsByCategory.put(categoryName, innerMap);
        }
        innerMap.put(_nextProductId, newImportedProduct);
  
        NavigableMap<Integer, Product> innerMapOrigin = _productsByOrigin.get(country);
        if (innerMapOrigin == null) {
          innerMapOrigin = new TreeMap<>();
          _productsByOrigin.put(country, innerMapOrigin);
        }
        innerMapOrigin.put(_nextProductId, newImportedProduct);

        _nextProductId++;
        return newImportedProduct;
      }
  
      return null;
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

  // Getter Methods

  public List<Company> getCompanies() {
    List<Company> companies = new ArrayList<>(_companies.values());
    return Collections.unmodifiableList(companies);
  }

  public Company getCompanyById(int id) {
    return _companies.get(id);
  }

  /**
   * Read text input file at the beginning of the program and populates the
   * the state of this application with the domain entities represented in the text file.
   * 
   * @param filename name of the text input file to process
   * @throws UnrecognizedEntryException if some entry is not correct
   * @throws IOException if there is an IO erro while processing the text file
   **/
  void importFile(String filename) throws UnrecognizedEntryException, IOException
                       /* FIXME maybe other exceptions */ {
    //FIXME implement method
  }
}
