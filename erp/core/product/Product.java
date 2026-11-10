package erp.core.product;

import java.io.Serializable;

public abstract class Product implements Serializable {

     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final int _id;
     private final String _name;
     private final int _basePrice;
     private final int _baseDeliveryTime;
     private final Category _category;

     public Product(int id, String name, int basePrice, int baseDeliveryTime, Category category) {
          this._id = id;
          this._name = name;
          this._basePrice = basePrice;
          this._baseDeliveryTime = baseDeliveryTime;
          this._category = category;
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

     public String getCategoryName() {
          return _category.getCategoryName();
     }

     public abstract double calculateRecommendedPrice();
}
