package erp.core;
import java.io.Serializable;

public class InventoryItemDetails implements  Serializable {
     private Company _company;
     private int _amount;
     private double _priceMultiplier;
     private Product _product;

     void changeAmount(int delta) {
          
     }

}
