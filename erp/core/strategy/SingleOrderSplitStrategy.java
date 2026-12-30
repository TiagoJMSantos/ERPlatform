package erp.core.strategy;

import erp.core.purchase.Order;
import erp.core.purchase.PurchaseItem;
import erp.core.transport.OrderTransport;
import java.util.ArrayList;
import java.util.List;

/**
 * Split strategy that places all purchased items into a single order ("UNICA").
 */
public class SingleOrderSplitStrategy implements OrderSplitStrategy {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  @Override
  public String getName() {
    return "UNICA";
  }

  @Override
  public List<Order> splitOrders(
      int purchaseId, int purchaseDate, List<PurchaseItem> items, OrderTransport transport) {
    List<Order> orders = new ArrayList<>();
    orders.add(new Order(purchaseId, purchaseDate, items, transport));
    return orders;
  }
}
