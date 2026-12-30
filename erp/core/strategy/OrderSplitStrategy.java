package erp.core.strategy;

import erp.core.purchase.Order;
import erp.core.purchase.PurchaseItem;
import erp.core.transport.OrderTransport;
import java.io.Serializable;
import java.util.List;

/**
 * Strategy interface for splitting a purchase's lines into shipment orders.
 */
public interface OrderSplitStrategy extends Serializable {

  /** Returns the unique strategy identifier.
   * @return unique strategy identifier */
  String getName();

  /**
   * Splits purchase lines into one or more orders using the pre-built transport.
   *
   * @param purchaseId owning purchase identifier
   * @param purchaseDate date when the purchase is finalized
   * @param items fixed-price purchase lines to split
   * @param transport pre-decorated transport component applied to each order
   * @return ordered list of created orders
   */
  List<Order> splitOrders(
      int purchaseId, int purchaseDate, List<PurchaseItem> items, OrderTransport transport);
}
