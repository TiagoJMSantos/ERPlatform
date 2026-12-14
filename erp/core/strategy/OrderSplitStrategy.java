package erp.core.strategy;

import erp.core.ExtraService;
import erp.core.ShippingRate;
import erp.core.purchase.Order;
import erp.core.purchase.Purchase;
import java.io.Serializable;
import java.util.List;

/**
 * Strategy interface for splitting a purchase's lines into shipment orders.
 */
public interface OrderSplitStrategy extends Serializable {

  /** @return unique strategy identifier */
  String getName();

  /**
   * Splits the items of a purchase into one or more orders.
   *
   * @param purchase purchase whose items are being split
   * @param rate selected transport modality rate
   * @param services additional services applied to all resulting orders
   * @return ordered list of created orders
   */
  List<Order> splitOrders(Purchase purchase, ShippingRate rate, List<ExtraService> services);
}
