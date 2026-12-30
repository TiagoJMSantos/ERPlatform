package erp.core.product;
 
/** A product whose recommended price depends on total available stock. */
public class NationalProduct extends Product {
     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     /**
      * Creates a national product.
      * @param id product identifier
      * @param name product name
      * @param basePrice base price
      * @param baseDeliveryTime base delivery time in days
      * @param category product category
      */
     public NationalProduct(int id, String name, int basePrice, int baseDeliveryTime, Category category) {
          super(id, name, basePrice, baseDeliveryTime, category);
     }

     /** Returns the recommended price based on the current total stock.
      * @return recommended price based on the current total stock */
     @Override
     public double calculateRecommendedPrice() {
          int totalUnits = getTotalUnits();
          int basePrice = getBasePrice();
          
          if (totalUnits < 100) {
               return basePrice * 1.3;
          } else if (totalUnits > 10000) {
               return basePrice * 0.9;
          } else {
               return basePrice;
          }
          
     }

     /** Returns the product type label.
      * @return product type label */
     @Override
     public String getType() {
          return "NACIONAL";
     }
}
