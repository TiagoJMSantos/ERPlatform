package erp.core.strategy;

import erp.core.purchase.Order;
import erp.core.purchase.PurchaseItem;
import erp.core.transport.OrderTransport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Split strategy grouping lines up to average delivery delay into one order and
 * sending slower lines in separate individual orders ("PRAZO").
 */
public class DeliveryTimeSplitStrategy implements OrderSplitStrategy {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  @Override
  public String getName() {
    return "PRAZO";
  }

  @Override
  public List<Order> splitOrders(
      int purchaseId, int purchaseDate, List<PurchaseItem> items, OrderTransport transport) {
    double averageDelay = computeAverageDelay(items);
    List<PurchaseItem> fastGroup = new ArrayList<>();
    List<Order> orders = new ArrayList<>();

    for (PurchaseItem item : items) {
      if (item.getBaseDeliveryTime() <= averageDelay) {
        fastGroup.add(item);
      } else {
        orders.add(new Order(purchaseId, purchaseDate, List.of(item), transport));
      }
    }

    if (!fastGroup.isEmpty()) {
      orders.add(new Order(purchaseId, purchaseDate, fastGroup, transport));
    }

    Collections.sort(orders);
    return orders;
  }

  private double computeAverageDelay(List<PurchaseItem> items) {
    int total = 0;
    for (PurchaseItem item : items) {
      total += item.getBaseDeliveryTime();
    }
    return total / (double) items.size();
  }
}
