package erp.core;
import java.io.Serializable;

public class ImportedProduct extends Product implements Serializable, CountryOriginProvider {
     private final String _country;
     private final double _tariff;
     private final int _internationalDeliveryTime;

     public ImportedProduct(int id, String name, int basePrice, int baseDeliveryTime
          ,Category category, String country, double tariff, int internationalDeliveryTime) {

          super(id, name, basePrice, baseDeliveryTime, category);
          this._country = country;
          this._tariff = tariff;
          this._internationalDeliveryTime = internationalDeliveryTime;

     }
     
     public double calculateRecommendedPrice() {
          return 1;
     }
}