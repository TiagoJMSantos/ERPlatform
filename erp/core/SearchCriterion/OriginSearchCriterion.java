package erp.core.SearchCriterion;

import erp.core.product.Product;

public class OriginSearchCriterion implements ProductSearchCriterion {
     private static final long serialVersionUID = 202608261200L;

     @Override
     public boolean matches(Product product, String term) {
          return product.hasOriginCountry(term);
     }
}