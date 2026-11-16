package erp.core.product;
import erp.core.exception.UnknownCategoryException;

/** Product categories supported by the ERP. */
public enum Category {
     ALIMENTAR("ALIMENTAR", 0.06),
     ELECTRONICA("ELECTRONICA", 0.23),
     VESTUARIO("VESTUARIO", 0.23);

     private final String _label;
     private final double _taxRate;

     Category(String label, double taxRate) {
          _label = label;
          _taxRate = taxRate;
     }

     /** @return external label used in the import and display formats */
     public String getLabel() {
          return _label;
     }

     /** @return tax rate associated with this category */
     public double getTaxRate() {
          return _taxRate;
     }

     /**
      * Resolves a category without case sensitivity.
      * @param text category label to resolve
      * @return matching category
      * @throws UnknownCategoryException if no category matches
      */
     public static Category fromString(String text) throws UnknownCategoryException {
          for (Category c : Category.values()) {
               if (c.name().equalsIgnoreCase(text.trim()) || c._label.equalsIgnoreCase(text.trim())) {
                    return c;
               }
          }
          throw new UnknownCategoryException("Unknown Category: " + text);
     }

     /** @return category label */
     @Override
     public String toString() {
          return _label;
     }
}
