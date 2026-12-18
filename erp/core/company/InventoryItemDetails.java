package erp.core.company;
import java.io.Serializable;
import java.util.Locale;

import erp.core.product.Product;

/** Describes a product's stock and price multiplier at one company. */
public class InventoryItemDetails implements Serializable {
     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;
     private final Company _company;
     private int _amount;
     private double _priceMultiplier;
     private final Product _product;

     /**
      * Creates inventory details and associates them with the product.
      * @param company supplying company
      * @param amount available units
      * @param priceMultiplier selling-price multiplier
      * @param product supplied product
      */
     public InventoryItemDetails(Company company, int amount, double priceMultiplier, Product product) {
          this._company = company;
          this._amount = amount;
          this._priceMultiplier = priceMultiplier;
          this._product = product;
     }

     /** @return available units */
     public int getAmount() {
          return this._amount;
     }

     /** @return supplied product */
     public Product getProduct() {
          return this._product;
     }

     /** @return associated company */
     public Company getCompany() {
          return this._company;
     }

     /** @return base delivery time of the supplied product */
     public int baseDeliveryTime() {
          return _product.getBaseDeliveryTime();
     }

     /** @return current selling price for one unit */
     public double price() {
          double recommendedPrice = _product.calculateRecommendedPrice();
          return Math.round(recommendedPrice * _priceMultiplier * 100) / 100.0;

     }

     /** Adds a delta to the available stock.
      * @param delta amount to add to the available stock */
     void changeAmount(int delta) {
          this._amount += delta;
     }

     /** Updates the selling-price multiplier.
      * @param priceMultiplier new selling-price multiplier */
     void changeMultiplier(double priceMultiplier) {
          this._priceMultiplier = priceMultiplier;
     }
     
     /** @return company, product, stock, multiplier and price in display format */
     @Override
     public String toString() {
          String price = String.format(Locale.ROOT, "%.2f", this.price());
          return _company.getCompanyId() + " - " + _product.getId() + " - " + _amount + " - " + _priceMultiplier + " - " + price;
     }

}
