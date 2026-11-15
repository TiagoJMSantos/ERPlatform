package erp.core.product;
import java.io.Serializable;
 
public class NationalProduct extends Product implements Serializable {

     public NationalProduct(int id, String name, int basePrice, int baseDeliveryTime, Category category) {
          super(id, name, basePrice, baseDeliveryTime, category);
     }

     public double calculateRecommendedPrice() {
          return 1;
     }

     public String getType() {
          return "NACIONAL";
     }
}