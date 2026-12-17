package erp.core.search;

import erp.core.product.Product;
import java.io.Serializable;

/**
 * Strategy interface for matching products against a search term.
 */
public interface ProductSearchCriterion extends Serializable {
  boolean matches(Product product, String term);
}
