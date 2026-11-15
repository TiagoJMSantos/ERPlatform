package erp.core.client;
import java.io.Serializable;
import java.util.Collections;
import java.util.Map;

import erp.core.Basket;

public class Client implements Serializable {

     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final String _email;
     private final String _name;
     private double _moneySpent;
     private Map<Integer, Basket> _baskets;
     //private List<Notification> _notifications;
     //private ChangeTracker _changeTracker;

     public Client(String email, String name) {
          this._email = email;
          this._name = name;
          this._moneySpent = 0;
     }

     public String getClientsEmail() {
          return this._email;
     }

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

     @Override
     public String toString() {
          String moneySpent = String.format("%.2f", _moneySpent);
          return this._email + " - " + this._name + " - " + moneySpent;
     }

}
