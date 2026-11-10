package erp.core;
import erp.core.exception.*;
import erp.core.client.*;
import erp.core.company.*;
import erp.core.product.*;
import erp.core.purchase.*;
import erp.core.basket.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.TreeMap;
import java.util.HashSet;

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
  private Map<Integer, Company> _companies;
  private Set<String> _companiesNames;
  private Map<String, Client> _clients;
  private Map<String, Product> _products;
  private Collection<Purchase> _purchases;
  private Map<String, Category> _categories;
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
    this._companiesNames = new HashSet<>();
    this._clients = new TreeMap<>();
    this._products = new TreeMap<>();
    this._categories = new TreeMap<>();
  }

  public Company registerCompany(String name) {
    Company newCompany = null;
    if (!_companiesNames.contains(name)) {
      newCompany = new Company(_nextCompanyId, name);
      _companies.put(_nextCompanyId, newCompany);
      _companiesNames.add(name);
      _nextCompanyId++;
    }
    return newCompany;
  }

  public Client registerClient(String name, String email) {
    Client newClient = null;
    if (!_clients.containsKey(email)) {
      newClient = new Client(email, name);
      _clients.put(email, newClient);
    }
    return newClient;
  }

  public NationalProduct registerNationalProduct(String name, int basePrice, int baseDeliveryTime, Category category) {
    NationalProduct newNationalProduct = null;
    if (!_products.containsKey(name)) {
      newNationalProduct = new NationalProduct(_nextProductId, name, basePrice, baseDeliveryTime, category);
      _products.put(name, newNationalProduct);
      _nextProductId++;
    }
    return newNationalProduct;
  }
  
  public ImportedProduct registerImportedProduct(String name, int basePrice, int baseDeliveryTime, 
    int internationalDeliveryTime, Category category, String country, double tariff) {
      ImportedProduct newImportedProduct = null;
      if (!_products.containsKey(name)) {
        newImportedProduct = new ImportedProduct(_nextProductId, name, basePrice, baseDeliveryTime, category, country, tariff, internationalDeliveryTime);
        _products.put(name, newImportedProduct);
        _nextProductId++;
      }
      return newImportedProduct;
  }

  public Category registerCategory(String name) {
    Category newCategory = null;
    if (!_categories.containsKey(name)) {
      newCategory = new Category(name);
      _categories.put(name, newCategory);
    }
    return newCategory;
  }

  public void registerPurchase(Purchase purchase) {
    
  }

  public Purchase createPurchase(Client client, Company company) {
    Purchase newPurchase = new Purchase(_nextPurchaseId, date, client, company);
    return newPurchase;
  }

  // public TransportModality registerTransportModality(String name, int tariff, int deliveryTime) {
    
  // }

  // public Service registerAdditionalService(String name, int tariff, int deliveryTime) {
    
  // }

  // public void addBuyStrategy(BuyStrategy strategy) {

  // }

  // public void addSearchCriterion(ProductSearchCriterion criterion) {

  // }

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
