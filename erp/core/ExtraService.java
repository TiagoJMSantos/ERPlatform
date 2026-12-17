package erp.core;

import erp.core.transport.ExtraServiceDecorator;
import erp.core.transport.OrderTransport;
import java.io.Serializable;

/**
 * Represents an immutable additional service that can be attached to orders.
 */
public class ExtraService implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final String _name;
  private final int _cost;
  private final int _processingTime;

  /**
   * Creates an additional service definition.
   *
   * @param name unique service identifier
   * @param cost additional monetary cost per order
   * @param processingTime additional preparation time in days
   * @throws IllegalArgumentException if arguments are invalid
   */
  public ExtraService(String name, int cost, int processingTime) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Invalid extra service name");
    }
    if (cost < 0 || processingTime < 0) {
      throw new IllegalArgumentException("Cost and processing time must be non-negative");
    }
    _name = name.trim();
    _cost = cost;
    _processingTime = processingTime;
  }

  /** @return service identifier */
  public String getName() {
    return _name;
  }

  /** @return additional monetary cost */
  public int getCost() {
    return _cost;
  }

  /** @return additional processing time in days */
  public int getProcessingTime() {
    return _processingTime;
  }

  /**
   * Wraps an order transport component with this extra service.
   *
   * @param transport transport component to decorate
   * @return decorated transport component
   */
  public OrderTransport decorate(OrderTransport transport) {
    return new ExtraServiceDecorator(transport, this);
  }

  /** @return service identifier */
  @Override
  public String toString() {
    return _name;
  }
}
