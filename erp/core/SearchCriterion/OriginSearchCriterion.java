package erp.core.SearchCriterion;

import erp.core.product.CountryOriginProvider;
import erp.core.product.Product;

public class OriginSearchCriterion implements ProductSearchCriterion {
     private static final long serialVersionUID = 202608261200L;

     /**     (non-Javadoc)
      * 
      * @see erp.core.SearchCriterion.ProductSearchCriterion#matches(erp.core.product.Product, java.lang.String)
      */
     @Override
     public boolean matches(Product product, String term) {
     if (product instanceof CountryOriginProvider provider) {
          return provider.getOriginCountry().equalsIgnoreCase(term.trim());
     }
     return false; 
     }
}