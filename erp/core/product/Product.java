package erp.core.product;

import java.io.Serializable;
import java.util.Locale;
import java.util.NavigableMap;
import java.util.TreeMap;

import erp.core.company.InventoryItemDetails;

/** Common state and behavior shared by all ERP products. */
@SuppressWarnings("serial")
public abstract class Product implements Serializable {

     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final int _id;
     private final String _name;
     private final int _basePrice;
     private final int _baseDeliveryTime;
     private final Category _category;
     // MAP with (CompanyID, InventoryItemDetails)
     private final NavigableMap<Integer, InventoryItemDetails> _amountExisting;

     /**
      * Creates a product with its common attributes.
      * @param id product identifier
      * @param name product name
      * @param basePrice base price
      * @param baseDeliveryTime base delivery time in days
      * @param category product category
      */
     public Product(int id, String name, int basePrice, int baseDeliveryTime, Category category) {
          this._id = id;
          this._name = name;
          this._basePrice = basePrice;
          this._baseDeliveryTime = baseDeliveryTime;
          this._category = category;
          this._amountExisting = new TreeMap<>();
     }

     /** @param inventoryItem inventory contribution to associate with this product */
     public void addProductAmount(InventoryItemDetails inventoryItem) {
          this._amountExisting.put(inventoryItem.getCompany().getCompanyId(), inventoryItem);
     }

     /** @return product identifier */
     public int getId() {
          return this._id;
     }

     /** @return product name */
     public String getName() {
          return this._name;
     }

     /** @return base price */
     public int getBasePrice() {
          return this._basePrice;
     }

     /** @return base delivery time in days */
     public int getBaseDeliveryTime() {
          return this._baseDeliveryTime;
     }

     /** @return product category */
     public Category getCategoryName() {
          return _category;
     }

     /** @return total units represented by the associated inventory details */
     public int getTotalUnits() {
          return _amountExisting.values().stream()
          .mapToInt(InventoryItemDetails::getAmount)
          .sum();
     }

     public boolean hasOriginCountry(String country) {
          return false;
     }

     /** @return product recommended price */
     public abstract double calculateRecommendedPrice();

     /** @return product type label */
     public abstract String getType();

     /** @return product attributes in display format */
     @Override
     public String toString() {
          double basePriceDouble = this._basePrice;

          String basePrice = String.format(Locale.ROOT, "%.2f", basePriceDouble);

          String recommendedPrice = String.format(Locale.ROOT, "%.2f", calculateRecommendedPrice());

          return this._id + " - " + getType() + " - " + this._name + " - " + this._category.toString() + " - " + basePrice 
          + " - " + recommendedPrice + " - " + this._baseDeliveryTime + " - " + getTotalUnits();
     }
}
