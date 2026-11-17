package erp.core.SearchCriterion;

import erp.core.product.Product;

public class CategorySearchCriterion implements ProductSearchCriterion {
     /**     (non-Javadoc)
      * 
      * @see erp.core.SearchCriterion.ProductSearchCriterion#matches(erp.core.product.Product, java.lang.String)
      */
     @Override
     public boolean matches(Product product, String term) {
          return product.getCategoryName().toString().equalsIgnoreCase(term.trim());
     }
}