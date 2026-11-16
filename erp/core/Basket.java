package erp.core;
import java.io.Serializable;
import java.util.Collection;
import java.util.ArrayList;
import erp.core.basket.BasketItem;
import erp.core.client.*;
import erp.core.company.*;
import erp.core.purchase.*;

/**
 * A client's shopping basket at one company: what it intends to buy, and how it
 * wants the purchase shipped.
 *
 * <p>The basket menu is opened <em>over</em> a basket, so this class is the
 * receiver of every command in {@code erp.app.basket}. Its name and package are
 * fixed by that code; its content is yours to define.</p>
 */
public class Basket implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;
  private final Client _client;
  private final Company _company;
  private Collection<BasketItem> _basketItems;
  // private TransportModality _modality;
  // private Collection<AdditionalService> _service;
  // private ChangeTracker _changeTracker;

  /**
   * Creates an empty basket for a client at a company.
   *
   * @param client client who owns the basket
   * @param company company from which the client intends to buy
   */
  public Basket(Client client, Company company) {
    this._client = client;
    this._company = company;
    _basketItems = new ArrayList<>();
  }

  /**
   * Calculates the current total value of the basket.
   *
   * @return current basket total
   */
  public double calculateTotalPrice() {
    return 1;
  }
  
  /**
   * Checks whether the basket can be converted into a purchase.
   *
   * @return {@code true} when the basket is ready for checkout
   */
  public boolean canBePurchased() {
    return true;
  }

  /* public setStrategy(BuyStrategy strategy) {

  }

  public setTransportModality(TransportModality modality) {
  
  }

  public addService(AdditionalService service) {
  
  }

  */

  /** Removes all items and purchase options from the basket. */
  public void clear() {

  }

  /**
   * Converts this basket into a purchase in the supplied ERP system.
   *
   * @param erp ERP system where the purchase is created
   * @return purchase created from this basket
   */
  public Purchase purchaseBasket(Erp erp) {
    return new Purchase(1, 1, _client, _company);
  }

}
