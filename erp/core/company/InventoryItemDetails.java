package erp.core.company;
import java.io.Serializable;

import erp.core.product.Product;

public class InventoryItemDetails implements  Serializable {
     private Company _company;
     private int _amount;
     private double _priceMultiplier;
     private Product _product;

     void changeAmount(int delta) {
          
     }

}
