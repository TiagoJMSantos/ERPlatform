package erp.core.purchase;
import java.util.Collection;

public class Order {
     
     private Purchase _purchase;
     private Collection<PurchaseItem> _purchaseItems;
     // private Collection<TransportModality> _modalities;
     // private Collection<AdditionalService> _services;

     public int getBaseDeliveryTime() {
          return 1;
     }

     public int getDeliveryTime() {
          return 1;
     }

     public int getDeliveryDate() {
          return 1;
     }

     public double calculateItemsValue() {
          return 1;
     }

     public int calculateProcessingCost() {
          return 1;
     }

     public double calculateTotalCost() {
          return 1;
     }

     public boolean hasOrderArrived(int currentDate) {
          return true;
     }

     public boolean arrivesTomorrow(int currentDate) {
          return true;
     }

}
