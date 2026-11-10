package erp.core.purchase;

import java.io.Serializable;
import java.util.Collection;
import erp.core.client.*;
import erp.core.company.*;

public class Purchase implements Serializable {
     
     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final int _id;
     private final int _date;
     private final Client _client;
     private final Company _company;
     private Collection<Order> _orders;
     private Collection<PurchaseItem> _purchaseItems;

     public Purchase(int id, int date, Client client, Company company) {
          this._id = id;
          this._date = date;
          this._client = client;
          this._company = company;
     }

     public int getPurchaseId() {
          return this._id;
     }

     public int getPurchaseDate() {
          return this._date;
     }

     public Client getPurchaseClient() {
          return this._client;
     }

     public Company getPurchaseCompany() {
          return this._company;
     }

     public double calculateProductsTotal() {
          return 1;
     }

     public double calculateOrdersCost() {
          return 1;
     }

     public double calculateTotalPrice() {
          return 1;
     }

}