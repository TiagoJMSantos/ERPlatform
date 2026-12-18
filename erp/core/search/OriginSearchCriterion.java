package erp.core.search;

import erp.core.product.Product;

/** Matches imported products originating from the requested country. */
public class OriginSearchCriterion implements ProductSearchCriterion {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  @Override
  public boolean matches(Product product, String term) {
    return product.hasOriginCountry(term);
  }
}
