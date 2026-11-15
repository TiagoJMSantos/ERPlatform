package erp.core.product;

import java.io.Serializable;
import java.util.NavigableMap;
import java.util.TreeMap;

import erp.core.company.InventoryItemDetails;

public abstract class Product implements Serializable {

     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final int _id;
     private final String _name;
     private final int _basePrice;
     private final int _baseDeliveryTime;
     private final Category _category;
     private NavigableMap<Integer, InventoryItemDetails> _amountExisting;

     public Product(int id, String name, int basePrice, int baseDeliveryTime, Category category) {
          this._id = id;
          this._name = name;
          this._basePrice = basePrice;
          this._baseDeliveryTime = baseDeliveryTime;
          this._category = category;
          this._amountExisting = new TreeMap<>();
     }

     public void addProductAmount(InventoryItemDetails inventoryItem) {
          this._amountExisting.put(inventoryItem.getAmount(), inventoryItem);
     }

     public int getId() {
          return this._id;
     }

     public String getName() {
          return this._name;
     }

     public int getBasePrice() {
          return this._basePrice;
     }

     public int getBaseDeliveryTime() {
          return this._baseDeliveryTime;
     }

     public Category getCategoryName() {
          return _category;
     }

     public int getTotalUnits() {
          if (_amountExisting.isEmpty()) {
               return 0;
          } 
          return _amountExisting.keySet().stream().mapToInt(Integer::intValue).sum();
     }

     public abstract double calculateRecommendedPrice();

     public abstract String getType();

     @Override
     public String toString() {
          double basePriceDouble = this._basePrice;
          String basePrice = String.format("%.2f", basePriceDouble);
          String recommendedPrice = String.format("%.2f", calculateRecommendedPrice());
          return this._id + " - " + getType() + " - " + this._name + " - " + this._category.toString() + " - " + basePrice 
          + " - " + recommendedPrice + " - " + this._baseDeliveryTime + " - " + getTotalUnits();
     }

     @Override
     public boolean equals(Object other) {
          if (other == this)
               return true;
          if (!(other instanceof Product))
               return false;
          Product otherProduct = (Product) other;
          return this._name == otherProduct.getName();
     } 
}
