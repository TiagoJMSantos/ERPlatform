package erp.core.product;
import java.io.Serializable;

public class ImportedProduct extends Product implements Serializable, CountryOriginProvider {
     private final String _country;
     private final double _tariff;
     private final int _internationalDeliveryTime;

     // Constructor
     public ImportedProduct(int id, String name, int basePrice, int baseDeliveryTime
          ,Category category, String country, double tariff, int internationalDeliveryTime) {

          super(id, name, basePrice, baseDeliveryTime, category);
          this._country = country;
          this._tariff = tariff;
          this._internationalDeliveryTime = internationalDeliveryTime;

     }

     //Getters
     public String getOriginCountry() {
          return this._country;
     }

     public double getTariff() {
          return this._tariff;
     }

     public int getDeliveryTime() {
          return this._internationalDeliveryTime;
     }
     
     // Methods
     public double calculateRecommendedPrice() {
          return 1;
     }
}