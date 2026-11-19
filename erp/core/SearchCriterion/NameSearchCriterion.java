package erp.core.SearchCriterion;

import erp.core.product.Product;

public class NameSearchCriterion implements ProductSearchCriterion {
     private static final long serialVersionUID = 202608261200L;

     /**     (non-Javadoc)
      * 
      * @see erp.core.SearchCriterion.ProductSearchCriterion#matches(erp.core.product.Product, java.lang.String)
      */
     @Override
     public boolean matches(Product product, String term) {
     return product.getName().equalsIgnoreCase(term.trim()); 
     }
}