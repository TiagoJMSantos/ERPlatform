package erp.core.purchase;
import java.io.Serializable;
import java.util.Collection;

/** Represents one shipment belonging to a purchase. */
public class Order implements Serializable {
     
     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private Purchase _purchase;
     private Collection<PurchaseItem> _purchaseItems;

     /** @return greatest base delivery time among the order's products */
     public int getBaseDeliveryTime() {
          return 1;
     }

     /** @return delivery time after transport and service adjustments */
     public int getDeliveryTime() {
          return 1;
     }

     /** @return expected delivery date */
     public int getDeliveryDate() {
          return 1;
     }

     /** @return total value of the order's product items */
     public double calculateItemsValue() {
          return 1;
     }

     /** @return processing cost for this order */
     public int calculateProcessingCost() {
          return 1;
     }

     /** @return total order cost, including products and services */
     public double calculateTotalCost() {
          return 1;
     }

     /** @param currentDate date used for the arrival check @return whether the order arrived */
     public boolean hasOrderArrived(int currentDate) {
          return true;
     }

     /** @param currentDate current ERP date @return whether delivery is due tomorrow */
     public boolean arrivesTomorrow(int currentDate) {
          return true;
     }

}
