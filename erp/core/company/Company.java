package erp.core.company;
import erp.core.client.Client;
import erp.core.product.Product;
import erp.core.purchase.Purchase;
import erp.core.exception.InvalidPriceMultiplierException;
import erp.core.exception.InvalidStockChangingException;
import erp.core.exception.InvalidStockCreatingException;

import java.io.Serializable;

import java.util.Collection;
import java.util.Collections;
import java.util.NavigableMap;
import java.util.TreeMap;

public class Company implements Serializable {

     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final int _id;
     private final String _name;
     private final NavigableMap<Integer, InventoryItemDetails> _inventoryItemDetails;
     private final NavigableMap<String, Client> _clients;
     private final NavigableMap<Integer, Purchase> _purchases;

     /**
      * Constructor of class Company, receives the id of the new company and it corresponding name,
      * also starts the uninitialized variables (_inventoryItemDetails, _clients, _purchases)
      * @param id
      * @param name
      */
     public Company(int id, String name) {
          this._id = id;
          this._name = name;
          this._inventoryItemDetails = new TreeMap<>();
          this._clients = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
          this._purchases = new TreeMap<>();
     }

     /**
      * Getter responsible for returning the company's id
      * @return
      */
     public int getCompanyId() {
          return this._id;
     }

     /**
      * Getter responsible for returning the company's name
      * @return
      */
     public String getCompanyName() {
          return this._name;
     }

     /**
      * Verifies if the Company contains the product in its Inventory and the product has more than
      * 0 units in it's stock.
      * @param product
      * @return
      */
     public boolean supplies(Product product) {
          int prodId = product.getId();
          return _inventoryItemDetails.containsKey(prodId) &&
               _inventoryItemDetails.get(prodId).getAmount() > 0;
     }

     /**
      * Changes the stock and selling-price multiplier for a product.
      *
      * @param product product whose inventory is changed
      * @param stockDelta amount to add or remove
      * @param newMultiplier new selling-price multiplier
      * @throws InvalidPriceMultiplierException if the multiplier is negative
      * @throws InvalidStockChangingException if an existing stock would become negative
      * @throws InvalidStockCreatingException if a new item is created with negative stock
      */
     public void changeProductDetails(Product product, int stockDelta, 
     double newMultiplier) throws 
     InvalidPriceMultiplierException, InvalidStockChangingException, 
     InvalidStockCreatingException {
          if (!(newMultiplier > 0))
               throw new InvalidPriceMultiplierException("" + newMultiplier);

          int prodId = product.getId();

          if (_inventoryItemDetails.containsKey(prodId)) {
               InventoryItemDetails inventoryItem = _inventoryItemDetails.get(prodId);

               if (inventoryItem.getAmount() == 0 && stockDelta <= 0)
                    throw new InvalidStockCreatingException("" + stockDelta);

               if (inventoryItem.getAmount() + stockDelta < 0)
                    throw new InvalidStockChangingException("" + stockDelta);
               
               inventoryItem.changeAmount(stockDelta);
               inventoryItem.changeMultiplier(newMultiplier);
          } else {
               if (stockDelta <= 0) {
                    throw new InvalidStockCreatingException("" + stockDelta);
               } 

               InventoryItemDetails newItem = new 
                    InventoryItemDetails(this, stockDelta, newMultiplier, product);
               product.addProductAmount(newItem);

               _inventoryItemDetails.put(prodId, newItem);
          }
          
     }

     /**
      * Calculates the current selling price of a supplied product.
      * @param product product to price
      * @return current final price
      */
     public double calculateFinalPrice(Product product) {
          InventoryItemDetails details = _inventoryItemDetails.get(product.getId());
          return details == null ? 0.0 : details.price();
     }

     /** @return positive-stock inventory details */
     public Collection<InventoryItemDetails> getInventoryDetails() {
          return _inventoryItemDetails.values().stream()
          .filter(item -> item.getAmount() > 0)
          .toList();
     }

     /** @param product product to look up @return its inventory detail, if present */
     public InventoryItemDetails getInventoryDetail(Product product) {
          return _inventoryItemDetails.get(product.getId());
     }

     /** @return clients associated with this company */
     public Collection<Client> getClients() {
          return Collections.unmodifiableCollection(_clients.values());
     }

     /** @return purchases made at this company */
     public Collection<Purchase> getPurchases() {
          return Collections.unmodifiableCollection(_purchases.values());
     }

     /**
      * Decrements the available stock of a supplied product.
      *
      * @param product product whose stock is decremented
      * @param amount positive quantity to subtract
      */
     public void decreaseStock(Product product, int amount) {
          InventoryItemDetails details = _inventoryItemDetails.get(product.getId());
          if (details == null || amount <= 0 || details.getAmount() < amount) {
               throw new IllegalArgumentException("Insufficient inventory to decrease stock");
          }
          details.changeAmount(-amount);
     }

     /**
      * Records a finalized purchase and its purchasing client at this company.
      *
      * @param purchase finalized purchase
      */
     public void registerPurchase(Purchase purchase) {
          if (purchase == null) {
               throw new IllegalArgumentException("Purchase cannot be null");
          }
          _purchases.put(purchase.getPurchaseId(), purchase);
          Client client = purchase.getPurchaseClient();
          if (client != null) {
               _clients.put(client.getClientsEmail(), client);
          }
     }

     /** @return company identifier and name in display format */
     @Override 
     public String toString() {
          String result = "" + this._id + " - " + this._name;
          return result;
     }

}
