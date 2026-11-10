package erp.core.purchase;

import erp.core.product.*;

public class PurchaseItem {
 
     private final int _amount;
     private final double _unitPrice;
     private Purchase _purchase;
     private Product _product;

     public PurchaseItem(int amount, double unitPrice, Purchase purchase, Product product) {
          this._amount = amount;
          this._unitPrice = unitPrice;
          this._product = product;
          this._purchase = purchase;
     }

     public double calculateTotalPrice() {
          return 1;
     }

}
