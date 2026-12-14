package erp.core.strategy;

import erp.core.ExtraService;
import erp.core.ShippingRate;
import erp.core.purchase.Order;
import erp.core.purchase.Purchase;
import erp.core.purchase.PurchaseItem;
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
  public List<Order> splitOrders(Purchase purchase, ShippingRate rate, List<ExtraService> services) {
    List<PurchaseItem> items = purchase.getPurchaseItems();
    double averageDelay = computeAverageDelay(items);
    List<PurchaseItem> fastGroup = new ArrayList<>();
    List<Order> orders = new ArrayList<>();

    for (PurchaseItem item : items) {
      if (item.getBaseDeliveryTime() <= averageDelay) {
        fastGroup.add(item);
      } else {
        orders.add(createOrder(purchase, List.of(item), rate, services));
      }
    }

    if (!fastGroup.isEmpty()) {
      orders.add(createOrder(purchase, fastGroup, rate, services));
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

  private Order createOrder(
      Purchase purchase, List<PurchaseItem> items, ShippingRate rate, List<ExtraService> services) {
    Order order = new Order(purchase.getPurchaseId(), purchase.getPurchaseDate(), items, rate);
    order.addExtraServices(services);
    return order;
  }
}
