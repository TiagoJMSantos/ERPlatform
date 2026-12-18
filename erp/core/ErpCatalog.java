package erp.core;

import erp.core.search.ProductSearchCriterion;
import erp.core.client.Client;
import erp.core.company.Company;
import erp.core.company.InventoryItemDetails;
import erp.core.exception.DuplicateClientException;
import erp.core.exception.InvalidPriceMultiplierException;
import erp.core.exception.InvalidStockChangingException;
import erp.core.exception.InvalidStockCreatingException;
import erp.core.exception.UnknownClientByEmailException;
import erp.core.exception.UnknownCompanyByIdException;
import erp.core.exception.UnknownProductByIdException;
import erp.core.product.Product;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Holds entity registries and lookups for companies, clients, and products.
 */
@SuppressWarnings("serial")
class ErpCatalog implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private int _nextCompanyId = 1;
  private int _nextProductId = 1;
  private final NavigableMap<Integer, Company> _companies = new TreeMap<>();
  private final Map<String, Client> _clients = new HashMap<>();
  private final NavigableSet<Client> _clientsByName = new TreeSet<>();
  private final NavigableMap<Integer, Product> _products = new TreeMap<>();

  int registerCompany(String name) throws IllegalArgumentException {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Invalid company name");
    }
    int id = _nextCompanyId++;
    _companies.put(id, new Company(id, name));
    return id;
  }

  void registerClient(String name, String email)
      throws DuplicateClientException, IllegalArgumentException {
    if (name == null || email == null || name.trim().isEmpty() || email.trim().isEmpty()) {
      throw new IllegalArgumentException("Invalid client arguments");
    }
    String trimmedEmail = email.trim();
    String key = trimmedEmail.toLowerCase(Locale.ROOT);
    if (_clients.containsKey(key)) {
      throw new DuplicateClientException(key);
    }
    Client client = new Client(trimmedEmail, name);
    _clients.put(key, client);
    _clientsByName.add(client);
  }

  int nextProductId() {
    return _nextProductId++;
  }

  void addProduct(Product product) {
    if (product != null) {
      _products.put(product.getId(), product);
    }
  }

  void updateStock(int companyId, int productId, int delta, double multiplier)
      throws InvalidPriceMultiplierException, InvalidStockChangingException,
          InvalidStockCreatingException, UnknownCompanyByIdException,
          UnknownProductByIdException {
    Company company = getCompanyById(companyId);
    Product product = getProductById(productId);
    company.changeProductDetails(product, delta, multiplier);
  }

  List<Company> getCompanies() {
    return Collections.unmodifiableList(new ArrayList<>(_companies.values()));
  }

  List<Product> getProducts() {
    return Collections.unmodifiableList(new ArrayList<>(_products.values()));
  }

  Collection<Client> getClients() {
    return Collections.unmodifiableCollection(_clientsByName);
  }

  Company getCompanyById(int id) throws UnknownCompanyByIdException {
    Company company = _companies.get(id);
    if (company == null) {
      throw new UnknownCompanyByIdException("Unknown company: " + id);
    }
    return company;
  }

  Product getProductById(int id) throws UnknownProductByIdException {
    Product product = _products.get(id);
    if (product == null) {
      throw new UnknownProductByIdException("Unknown product: " + id);
    }
    return product;
  }

  Client getClientByEmail(String email) throws UnknownClientByEmailException {
    Client client = email == null ? null : _clients.get(email.trim().toLowerCase(Locale.ROOT));
    if (client == null) {
      throw new UnknownClientByEmailException(email);
    }
    return client;
  }

  List<InventoryItemDetails> getCompanyProducts(int id) throws UnknownCompanyByIdException {
    return Collections.unmodifiableList(new ArrayList<>(getCompanyById(id).getInventoryDetails()));
  }

  Collection<Client> getCompanyClients(int id) throws UnknownCompanyByIdException {
    return getCompanyById(id).getClients();
  }

  List<Product> searchProducts(ProductSearchCriterion criterion, String term) {
    return _products.values().stream()
        .filter(product -> criterion.matches(product, term))
        .toList();
  }
}
