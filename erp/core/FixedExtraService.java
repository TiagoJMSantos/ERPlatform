package erp.core;

import erp.core.transport.ExtraServiceDecorator;
import erp.core.transport.OrderTransport;

/**
 * Immutable additional service with a fixed monetary cost and processing delay per order.
 */
public class FixedExtraService implements ExtraService {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final String _name;
  private final int _cost;
  private final int _processingTime;

  /**
   * Creates a fixed-cost additional service definition.
   *
   * @param name unique service identifier
   * @param cost additional monetary cost per order
   * @param processingTime additional preparation time in days
   * @throws IllegalArgumentException if arguments are invalid
   */
  public FixedExtraService(String name, int cost, int processingTime) {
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

  @Override
  public String getName() {
    return _name;
  }

  @Override
  public int getCost() {
    return _cost;
  }

  @Override
  public int getProcessingTime() {
    return _processingTime;
  }

  @Override
  public OrderTransport decorate(OrderTransport transport) {
    return new ExtraServiceDecorator(transport, this);
  }

  @Override
  public String toString() {
    return _name;
  }
}
