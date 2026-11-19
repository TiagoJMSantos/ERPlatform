package erp.core.client;
import java.io.Serializable;
import java.util.Collections;
import java.util.Map;

import erp.core.Basket;

/** Represents a client registered in the ERP system. */
public class Client implements Serializable, Comparable<Client> {

     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final String _email;
     private final String _name;
     private double _moneySpent;
     private Map<Integer, Basket> _baskets;
     //private List<Notification> _notifications;
     //private ChangeTracker _changeTracker;

     /**
      * Creates a client.
      * @param email unique client email address
      * @param name client display name
      */
     public Client(String email, String name) {
          this._email = email;
          this._name = name;
          this._moneySpent = 0;
     }

     /** @return client's email address */
     public String getClientsEmail() {
          return this._email;
     }

     /** @return client's display name */
     public String getClientsName() {
          return this._name;
     }

     /*
     public List<Notification> consumeNotifications() {
          return Collections.unmodifiableList(List<Notification>);
     }

     public void addNotification(Notification notification) {
     
     }
     */

     void addMoneySpent(double amount) {

     }

     /** @return email, name and amount spent in display format */
     @Override
     public String toString() {
          String moneySpent = String.format("%.2f", _moneySpent);
          return this._email + " - " + this._name + " - " + moneySpent;
     }

     @Override
     public int compareTo(Client other) {
          int cmp = String.CASE_INSENSITIVE_ORDER.compare(this._name, other._name);
          if (cmp != 0)
               return cmp;
          return String.CASE_INSENSITIVE_ORDER.compare(this._email, other._email);
     }
}
