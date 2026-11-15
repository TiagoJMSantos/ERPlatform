package erp.core.company;
import java.io.Serializable;

import erp.core.product.Product;

public class InventoryItemDetails implements  Serializable {
     private Company _company;
     private int _amount;
     private double _priceMultiplier;
     private Product _product;

     public InventoryItemDetails(Company company, int amount, double priceMultiplier, Product product) {
          this._company = company;
          this._amount = amount;
          this._priceMultiplier = priceMultiplier;
          this._product = product;
          product.addProductAmount(this);
     }

     public int getAmount() {
          return this._amount;
     }

     public void changeAmount(int delta) {
          
     }

     @Override
     public String toString() {
          return "";
     }

}
