package erp.core.product;
import erp.core.exception.UnknownCategoryException;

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

     public String getLabel() {
          return _label;
     }

     public double getTaxRate() {
          return _taxRate;
     }

     public static Category fromString(String text) throws UnknownCategoryException {
          for (Category c : Category.values()) {
               if (c.name().equalsIgnoreCase(text.trim()) || c._label.equalsIgnoreCase(text.trim())) {
                    return c;
               }
          }
          throw new UnknownCategoryException("Unknown Category: " + text);
     }

     @Override
     public String toString() {
          return _label;
     }
}