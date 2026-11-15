package erp.core.product;
import java.io.Serializable;
 
public class NationalProduct extends Product implements Serializable {

     public NationalProduct(int id, String name, int basePrice, int baseDeliveryTime, Category category) {
          super(id, name, basePrice, baseDeliveryTime, category);
     }

     public double calculateRecommendedPrice() {
          int totalUnits = super.getTotalUnits();
          int basePrice = super.getBasePrice();
          if (totalUnits < 100) {
               return basePrice * 1.3;
          } else if (totalUnits > 10000) {
               return basePrice * 0.9;
          } else {
               return basePrice;
          }
     }

     public String getType() {
          return "NACIONAL";
     }
}