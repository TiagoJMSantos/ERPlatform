package erp.core.search;

import erp.core.product.Product;

/** Matches products whose name equals the requested term (case-insensitive). */
public class NameSearchCriterion implements ProductSearchCriterion {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  @Override
  public boolean matches(Product product, String term) {
    return term != null && product.getName().equalsIgnoreCase(term);
  }
}
