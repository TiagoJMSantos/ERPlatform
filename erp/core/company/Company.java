package erp.core.company;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;

import erp.core.client.Client;
import erp.core.product.Product;
import erp.core.purchase.Purchase;

public class Company implements Serializable {

     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final int _id;
     private final String _name;
     private Collection<InventoryItemDetails> _inventoryItemDetails;
     private Collection<Client> _clients;
     private Collection<Purchase> _purchases;

     public Company(int id, String name) {
          this._id = id;
          this._name = name;
          this._inventoryItemDetails = new ArrayList<>();
          this._clients = new HashSet<>();
          this._purchases = new ArrayList<>();
     }

     public int getCompanyId() {
          return this._id;
     }

     public String getCompanyName() {
          return this._name;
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

     void decreaseStock(Product product, int amount) {
          
     }

     void addClient(Client client) {

     }

     void addPurchase(Purchase purchase) {
          
     }

     @Override 
     public String toString() {
          String result = "" + this._id + " - " + this._name;
          return result;
     }

}
