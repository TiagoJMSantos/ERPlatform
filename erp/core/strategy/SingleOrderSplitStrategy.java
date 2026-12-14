package erp.core.strategy;

import erp.core.ExtraService;
import erp.core.ShippingRate;
import erp.core.purchase.Order;
import erp.core.purchase.Purchase;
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
  public List<Order> splitOrders(Purchase purchase, ShippingRate rate, List<ExtraService> services) {
    Order order = new Order(
        purchase.getPurchaseId(),
        purchase.getPurchaseDate(),
        purchase.getPurchaseItems(),
        rate);
    order.addExtraServices(services);
    List<Order> orders = new ArrayList<>();
    orders.add(order);
    return orders;
  }
}
