package erp.core.search;

import erp.core.product.Product;

public class NameSearchCriterion implements ProductSearchCriterion {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  @Override
  public boolean matches(Product product, String term) {
    return product.getName().equalsIgnoreCase(term.trim());
  }
}
