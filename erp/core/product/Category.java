package erp.core.product;
import erp.core.exception.UnknownCategoryException;

public enum Category {
     ALIMENTACAO("Alimentação", 0.06),
     ELETRONICA("Eletrónica", 0.23),
     VESTUARIO("Vestuário", 0.23);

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

     public static Category fromString(String text) {
          for (Category c : Category.values()) {
               if (c.name().equalsIgnoreCase(text.trim()) || c._label.equalsIgnoreCase(text.trim())) {
                    return c;
               }
          }
          throw new UnknownCategoryException("Categoria desconhecida: " + text);
     }

     @Override
     public String toString() {
          return _label;
     }
}