package erp.core.client;
import java.io.Serializable;
import java.util.Collections;
import java.util.Map;
import java.util.HashMap;

import erp.core.Basket;
import erp.core.company.Company;

/** Represents a client registered in the ERP system. */
public class Client implements Serializable, Comparable<Client> {

     @java.io.Serial
     private static final long serialVersionUID = 202608261200L;

     private final String _email;
     private final String _name;
     private double _moneySpent;
     private Map<Integer, Basket> _baskets;

     /**
      * Creates a client.
      * @param email unique client email address
      * @param name client display name
      */
     public Client(String email, String name) {
          this._email = email;
          this._name = name;
          this._moneySpent = 0;
          this._baskets = new HashMap<>();
     }

     /** @return client's email address */
     public String getClientsEmail() {
          return this._email;
     }

     /** @return client's display name */
     public String getClientsName() {
          return this._name;
     }

     /**
      * Retrieves an existing basket or creates a new one for the specified company.
      *
      * @param company supplying company
      * @return the client's basket for that company
      */
     public Basket getOrCreateBasket(Company company) {
          Basket basket = _baskets.get(company.getCompanyId());
          if (basket == null) {
               basket = new Basket(this, company);
               _baskets.put(company.getCompanyId(), basket);
          }

          return basket;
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

     @Override
     public boolean equals(Object o) {
          if (this == o)
               return true;
          if (o == null || getClass() != o.getClass())
               return false;
          Client other = (Client) o;
          return this._email.equalsIgnoreCase(other._email);
     }

     @Override
     public int hashCode() {
          return this._email.toLowerCase().hashCode();
     }

     /**
      * Checks whether the client has an active basket for the specified company.
      *
      * @param company supplying company
      * @return {@code true} if a basket exists, {@code false} otherwise
      */
     public boolean hasBasket(Company company) {
          return _baskets.containsKey(company.getCompanyId());
     }
}
