package erp.core.product;
import java.io.Serializable;

public class ImportedProduct extends Product implements Serializable, CountryOriginProvider {
     private final String _country;
     private final double _tariff;
     private final int _internationalDeliveryTime;

     // Constructor
     public ImportedProduct(int id, String name, int basePrice, int baseDeliveryTime
          ,Category category, String country, double tariff) {

          super(id, name, basePrice, baseDeliveryTime, category);
          this._country = country;
          this._tariff = tariff;
          this._internationalDeliveryTime = baseDeliveryTime + 1;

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
          return super.getBasePrice() * (100 + this._tariff) / 100;
     }

     public String getType() {
          return "IMPORTADO";
     }

     @Override
     public String toString() {
          return super.toString() + " - " + this._country + " - " + this._tariff;
     }
}