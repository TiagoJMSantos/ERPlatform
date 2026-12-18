package erp.core;

import erp.core.transport.OrderTransport;
import java.io.Serializable;

/**
 * Strategy/Decorator factory interface for additional services attachable to orders.
 */
public interface ExtraService extends Serializable {

  /** Returns the unique service identifier.
   * @return service identifier */
  String getName();

  /** Returns the additional monetary cost contributed by this service.
   * @return additional monetary cost */
  int getCost();

  /** Returns the additional processing time contributed by this service.
   * @return additional processing time in days */
  int getProcessingTime();

  /**
   * Wraps an order transport component with this extra service.
   *
   * @param transport transport component to decorate
   * @return decorated transport component
   */
  OrderTransport decorate(OrderTransport transport);
}
