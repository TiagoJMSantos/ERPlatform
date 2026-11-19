package erp.core.purchase;

import java.io.Serializable;
import erp.core.product.*;

/** Represents one product line in a purchase. */
public class PurchaseItem implements Serializable {
 
     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final int _amount;
     private final double _unitPrice;
     private Purchase _purchase;
     private Product _product;

     /**
      * Creates a purchase line.
      * @param amount purchased quantity
      * @param unitPrice fixed unit price
      * @param purchase owning purchase
      * @param product purchased product
      */
     public PurchaseItem(int amount, double unitPrice, Purchase purchase, Product product) {
          this._amount = amount;
          this._unitPrice = unitPrice;
          this._product = product;
          this._purchase = purchase;
     }

     /** @return line total price */
     public double calculateTotalPrice() {
          return 1;
     }

}
