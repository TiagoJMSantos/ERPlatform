package erp.core.purchase;

import java.io.Serializable;
import java.util.Collection;
import erp.core.client.*;
import erp.core.company.*;

/** Represents a client's purchase from one company on one date. */
public class Purchase implements Serializable {
     
     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final int _id;
     private final int _date;
     private final Client _client;
     private final Company _company;
     private Collection<Order> _orders;
     private Collection<PurchaseItem> _purchaseItems;

     /**
      * Creates a purchase.
      * @param id purchase identifier
      * @param date purchase date
      * @param client purchasing client
      * @param company supplying company
      */
     public Purchase(int id, int date, Client client, Company company) {
          this._id = id;
          this._date = date;
          this._client = client;
          this._company = company;
     }

     /** @return purchase identifier */
     public int getPurchaseId() {
          return this._id;
     }

     /** @return purchase date */
     public int getPurchaseDate() {
          return this._date;
     }

     /** @return purchasing client */
     public Client getPurchaseClient() {
          return this._client;
     }

     /** @return supplying company */
     public Company getPurchaseCompany() {
          return this._company;
     }

     /** @return total value of all purchased products */
     public double calculateProductsTotal() {
          return 1;
     }

     /** @return total cost of all orders */
     public double calculateOrdersCost() {
          return 1;
     }

     /** @return total purchase price */
     public double calculateTotalPrice() {
          return 1;
     }

}
