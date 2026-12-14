package erp.core;

import erp.core.SearchCriterion.CategorySearchCriterion;
import erp.core.SearchCriterion.NameSearchCriterion;
import erp.core.SearchCriterion.OriginSearchCriterion;
import erp.core.SearchCriterion.ProductSearchCriterion;
import erp.core.exception.DuplicateCriterionException;
import erp.core.exception.UnknownCategoryException;
import erp.core.product.Category;
import erp.core.strategy.DeliveryTimeSplitStrategy;
import erp.core.strategy.OrderSplitStrategy;
import erp.core.strategy.SingleOrderSplitStrategy;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

/**
 * Holds extensible configuration registries (criteria, rates, services, and split strategies).
 */
class ErpConfiguration implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final LinkedHashMap<String, ProductSearchCriterion> _searchCriteria = new LinkedHashMap<>();
  private final LinkedHashMap<String, ShippingRate> _shippingRates = new LinkedHashMap<>();
  private final LinkedHashMap<String, ExtraService> _extraServices = new LinkedHashMap<>();
  private final LinkedHashMap<String, OrderSplitStrategy> _splitStrategies = new LinkedHashMap<>();

  ErpConfiguration() {
    _searchCriteria.put("NOME", new NameSearchCriterion());
    _searchCriteria.put("CATEGORIA", new CategorySearchCriterion());
    _searchCriteria.put("ORIGEM", new OriginSearchCriterion());

    _extraServices.put("EMBRULHO", new ExtraService("EMBRULHO", 2, 1));
    _extraServices.put("CARTAO_OFERTA", new ExtraService("CARTAO_OFERTA", 1, 0));

    _splitStrategies.put("UNICA", new SingleOrderSplitStrategy());
    _splitStrategies.put("PRAZO", new DeliveryTimeSplitStrategy());
  }

  void registerSearchCriterion(String key, ProductSearchCriterion criterion)
      throws DuplicateCriterionException {
    if (key == null || criterion == null) {
      throw new IllegalArgumentException("Invalid search criterion registration");
    }
    String normalized = key.trim().toUpperCase(Locale.ROOT);
    if (_searchCriteria.containsKey(normalized)) {
      throw new DuplicateCriterionException(normalized);
    }
    _searchCriteria.put(normalized, criterion);
  }

  boolean checkCriterion(String key) {
    return key != null && _searchCriteria.containsKey(key.trim().toUpperCase(Locale.ROOT));
  }

  ProductSearchCriterion getCriterion(String key) {
    return key == null ? null : _searchCriteria.get(key.trim().toUpperCase(Locale.ROOT));
  }

  String[] getSearchCriteria() {
    return _searchCriteria.keySet().toArray(new String[0]);
  }

  void registerShippingRate(String modality, int cost, int days) {
    ShippingRate rate = new ShippingRate(modality, cost, days);
    _shippingRates.put(rate.getModality(), rate);
  }

  ShippingRate getShippingRate(String modality) {
    return _shippingRates.get(modality);
  }

  boolean hasShippingRates() {
    return !_shippingRates.isEmpty();
  }

  List<String> getShippingModalities() {
    return Collections.unmodifiableList(new ArrayList<>(_shippingRates.keySet()));
  }

  void registerExtraService(String name, int cost, int days) {
    ExtraService service = new ExtraService(name, cost, days);
    _extraServices.put(service.getName(), service);
  }

  ExtraService getExtraService(String name) {
    return _extraServices.get(name);
  }

  List<String> getExtraServices() {
    return Collections.unmodifiableList(new ArrayList<>(_extraServices.keySet()));
  }

  void registerSplitStrategy(OrderSplitStrategy strategy) {
    if (strategy != null) {
      _splitStrategies.put(strategy.getName(), strategy);
    }
  }

  OrderSplitStrategy getSplitStrategy(String name) {
    return _splitStrategies.get(name);
  }

  List<String> getSplitStrategies() {
    return Collections.unmodifiableList(new ArrayList<>(_splitStrategies.keySet()));
  }

  String[] getProductTypes() {
    return new String[] { "NACIONAL", "IMPORTADO" };
  }

  String[] getCategories() {
    Category[] values = Category.values();
    String[] names = new String[values.length];
    for (int i = 0; i < values.length; i++) {
      names[i] = values[i].getLabel();
    }
    return names;
  }

  Category parseCategory(String text) throws UnknownCategoryException {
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
}
