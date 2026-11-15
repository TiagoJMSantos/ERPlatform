package erp.core.company;
import java.io.Serializable;

import erp.core.product.Product;

public class InventoryItemDetails implements Serializable {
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

     public Product getProduct() {
          return this._product;
     }

     public double price() {
          return _product.calculateRecommendedPrice() * _priceMultiplier;
     }

     public void changeAmount(int delta) {
          this._amount += delta;
     }

     public void changeMultiplier(double priceMultiplier) {
          this._priceMultiplier = priceMultiplier;
     }

     @Override
     public String toString() {
          String price = String.format("%.2f", this.price());
          return _company.getCompanyId() + " - " + _product.getId() + " - " + _amount + " - " + _priceMultiplier + " - " + price;
     }

}
