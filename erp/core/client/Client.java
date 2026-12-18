package erp.core.client;

import erp.core.Basket;
import erp.core.Notification;
import erp.core.company.Company;
import erp.core.notification.DefaultNotificationDelivery;
import erp.core.notification.NotificationDelivery;
import erp.core.notification.NotificationObserver;
import erp.core.strategy.OrderSplitStrategy;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Represents a client registered in the ERP system. */
@SuppressWarnings("serial")
public class Client implements Comparable<Client>, NotificationObserver {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final String _email;
  private final String _name;
  private double _moneySpent;
  private final Map<Integer, Basket> _baskets;
  private NotificationDelivery _notificationDelivery;

  /**
   * Creates a client.
   *
   * @param email unique client email address
   * @param name client display name
   */
  public Client(String email, String name) {
    this._email = email;
    this._name = name;
    this._moneySpent = 0;
    this._baskets = new HashMap<>();
    this._notificationDelivery = new DefaultNotificationDelivery();
  }

  /** @return client's email address */
  public String getClientsEmail() {
    return this._email;
  }

  /** @return client's display name */
  public String getClientsName() {
    return this._name;
  }

  /** @param amount positive purchase total to debit to this client */
  public void addMoneySpent(double amount) {
    if (amount > 0) {
      this._moneySpent += amount;
    }
  }

  /** @param delivery notification delivery mechanism to use for this client */
  public void setNotificationDelivery(NotificationDelivery delivery) {
    if (delivery != null) {
      this._notificationDelivery = delivery;
    }
  }

  /** Delivers an order notification to this client.
   * @param notification order notification to deliver to this client */
  @Override
  public void update(Notification notification) {
    if (notification != null) {
      this._notificationDelivery.deliver(notification);
    }
  }

  /** @return and clears pending notifications for this client in delivery order */
  public List<Notification> consumeNotifications() {
    return this._notificationDelivery.consumeNotifications();
  }

  /**
   * Retrieves an existing basket or creates a new one for the specified company.
   *
   * @param company supplying company
   * @param defaultStrategy default order split strategy for a newly created basket
   * @return the client's basket for that company
   */
  public Basket getOrCreateBasket(Company company, OrderSplitStrategy defaultStrategy) {
    Basket basket = _baskets.get(company.getCompanyId());
    if (basket == null) {
      basket = new Basket(this, company, defaultStrategy);
      _baskets.put(company.getCompanyId(), basket);
    }
    return basket;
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

  /** @return email, name and amount spent in display format */
  @Override
  public String toString() {
    String moneySpent = String.format(Locale.ROOT, "%.2f", _moneySpent);
    return this._email + " - " + this._name + " - " + moneySpent;
  }

  @Override
  public int compareTo(Client other) {
    int cmp = String.CASE_INSENSITIVE_ORDER.compare(this._name, other._name);
    if (cmp != 0) {
      return cmp;
    }
    return String.CASE_INSENSITIVE_ORDER.compare(this._email, other._email);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Client other = (Client) o;
    return this._email.equalsIgnoreCase(other._email);
  }

  @Override
  public int hashCode() {
    return this._email.toLowerCase(Locale.ROOT).hashCode();
  }
}
