package erp.core.product;

/** Product categories supported by the ERP. */
public enum Category {
     ALIMENTAR("ALIMENTAR"),
     ELECTRONICA("ELECTRONICA"),
     VESTUARIO("VESTUARIO");

     private final String _label;

     Category(String label) {
          _label = label;
     }

     /** Returns the external label for this category.
      * @return external label used in the import and display formats */
     public String getLabel() {
          return _label;
     }

     /** @return category label */
     @Override
     public String toString() {
          return _label;
     }
}
