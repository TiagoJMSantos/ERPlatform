package erp.core.search;

import erp.core.product.Product;

/** Matches products belonging to the requested category. */
public class CategorySearchCriterion implements ProductSearchCriterion {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  @Override
  public boolean matches(Product product, String term) {
    return term != null && product.getCategoryName().toString().equalsIgnoreCase(term);
  }
}
