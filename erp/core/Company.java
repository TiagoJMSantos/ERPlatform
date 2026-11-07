package erp.core;
import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;

public class Company implements Collection {
     private final int _id;
     private final String _name;
     private Collection<InventoryItemDetails> _inventoryItemDetails;
     private Collection<Client> _clients;
     private Collection<Purchase> _purchases;

     public Company(int id, String name) {
          this._id = id;
          this._name = name;
     }

     public void changeProductDetails(Product product, int stockDelta, double newPriceMultiplier) {

     }

     public boolean supplies(Product product) {
          return true;
     }

     public double calculateFinalPrice(Product product) {
          return 1;
     }

     public Collection<InventoryItemDetails> getInventoryDetails() {
          return Collections.unmodifiableCollection(_inventoryItemDetails);
     }

     public InventoryItemDetails getInventoryDetail(Product product) {
          return new InventoryItemDetails();
     }

     public Collection<Client> getClients() {
          return Collections.unmodifiableCollection(_clients);
     }

     public Collection<Purchase> getPurchases() {
          return Collections.unmodifiableCollection(_purchases);
     }

}
