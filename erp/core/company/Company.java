package erp.core.company;
import erp.core.client.Client;
import erp.core.product.Product;
import erp.core.purchase.Purchase;
import erp.core.exception.*;

import java.io.Serializable;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.List;

public class Company implements Serializable {

     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final int _id;
     private final String _name;
     private NavigableMap<Integer, InventoryItemDetails> _inventoryItemDetails;
     private NavigableMap<String, Client> _clients;
     private NavigableMap<Integer, Purchase> _purchases;

     public Company(int id, String name) {
          this._id = id;
          this._name = name;
          this._inventoryItemDetails = new TreeMap<>();
          this._clients = new TreeMap<>();
          this._purchases = new TreeMap<>();
     }

     public int getCompanyId() {
          return this._id;
     }

     public String getCompanyName() {
          return this._name;
     }

     public boolean supplies(Product product) {
          int prodId = product.getId();
          return _inventoryItemDetails.containsKey(prodId) &&
               _inventoryItemDetails.get(prodId).getAmount() > 0;
     }

     public void changeProductDetails(Product product, int stockDelta, double newMultiplier)
      throws InvalidPriceMultiplierException, InvalidStockChangingException, 
      InvalidStockCreatingException {
          if (newMultiplier < 0)
               throw new InvalidPriceMultiplierException("" + newMultiplier);

          int prodId = product.getId();
          if (_inventoryItemDetails.containsKey(prodId)) {
               InventoryItemDetails inventoryItem = _inventoryItemDetails.get(prodId);

               if (inventoryItem.getAmount() + stockDelta < 0)
                    throw new InvalidStockChangingException("" + stockDelta);

               inventoryItem.changeAmount(stockDelta);
               inventoryItem.changeMultiplier(newMultiplier);
          } else {
               if (stockDelta < 0) {
                    throw new InvalidStockCreatingException("" + stockDelta);
               } 

               InventoryItemDetails newItem = new 
                    InventoryItemDetails(this, stockDelta, newMultiplier, product);
               product.addProductAmount(newItem);

               _inventoryItemDetails.put(prodId, newItem);
          }
          
     }

     public double calculateFinalPrice(Product product) {
          return 1;
     }

     public Collection<InventoryItemDetails> getInventoryDetails() {
          return _inventoryItemDetails.values().stream()
          .filter(item -> item.getAmount() > 0)
          .toList();
     }

     public InventoryItemDetails getInventoryDetail(Product product) {
          return _inventoryItemDetails.get(product.getId());
     }

     public Collection<Client> getClients() {
          return Collections.unmodifiableCollection(_clients.values());
     }

     public Collection<Purchase> getPurchases() {
          return Collections.unmodifiableCollection(_purchases.values());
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
