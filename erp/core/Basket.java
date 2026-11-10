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

  public Basket(Client client, Company company) {
    this._client = client;
    this._company = company;
    _basketItems = new ArrayList<>();
  }

  public double calculateTotalPrice() {
    return 1;
  }
  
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

  public void clear() {

  }

  public Purchase purchaseBasket(Erp erp) {
    return new Purchase(1, 1, _client, _company);
  }

}
