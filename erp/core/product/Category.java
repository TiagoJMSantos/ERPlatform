package erp.core.product;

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

     /** @return category label */
     @Override
     public String toString() {
          return _label;
     }
}
