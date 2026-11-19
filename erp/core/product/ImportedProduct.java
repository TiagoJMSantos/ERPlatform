package erp.core.product;
/** A product whose recommended price includes an import tariff. */
public class ImportedProduct extends Product implements CountryOriginProvider {
     private static final long serialVersionUID = 202608261200L;
     private final String _country;
     private final double _tariff;
     private final int _internationalDeliveryTime;

     /**
      * Creates an imported product.
      * @param id product identifier
      * @param name product name
      * @param basePrice base price
      * @param baseDeliveryTime base delivery time in days
      * @param category product category
      * @param country country of origin
      * @param tariff customs tariff percentage
      */
     public ImportedProduct(int id, String name, int basePrice, int baseDeliveryTime
          ,Category category, String country, double tariff) {

          super(id, name, basePrice, baseDeliveryTime, category);
          this._country = country;
          this._tariff = tariff;
          this._internationalDeliveryTime = baseDeliveryTime + 1;

     }

     /** @return country of origin */
     @Override 
     public String getOriginCountry() {
          return this._country;
     }

     /** @return customs tariff percentage */
     public double getTariff() {
          return this._tariff;
     }

     /** @return international delivery time in days */
     public int getDeliveryTime() {
          return this._internationalDeliveryTime;
     }
     
     /** @return recommended price after applying the customs tariff */
     public double calculateRecommendedPrice() {
          return super.getBasePrice() * (100 + this._tariff) / 100;
     }

     /** @return product type label */
     public String getType() {
          return "IMPORTADO";
     }

     /** @return base product display followed by origin and tariff */
     @Override
     public String toString() {
          return super.toString() + " - " + this._country + " - " + this._tariff;
     }
}
