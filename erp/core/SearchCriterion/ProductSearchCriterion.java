package erp.core.SearchCriterion;

import erp.core.product.Product;
import java.io.Serializable;

public interface ProductSearchCriterion extends Serializable {
     /**
      * Verifies if the product matches the criterion provided
      * @param product
      * @param term
      * @return
      */
     boolean matches(Product product, String term);
}