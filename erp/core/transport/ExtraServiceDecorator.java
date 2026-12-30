package erp.core.transport;

/**
 * Concrete Decorator adding a fixed-cost extra service's cost, time, and label.
 */
public class ExtraServiceDecorator extends TransportDecorator {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final String _serviceName;
  private final int _cost;
  private final int _processingTime;

  /**
   * Decorates a transport component with an additional fixed-cost service.
   *
   * @param wrapped underlying transport component
   * @param serviceName unique service identifier
   * @param cost additional monetary cost per order
   * @param processingTime additional preparation time in days
   * @throws IllegalArgumentException if arguments are invalid
   */
  public ExtraServiceDecorator(
      OrderTransport wrapped, String serviceName, int cost, int processingTime) {
    super(wrapped);
    if (serviceName == null || serviceName.trim().isEmpty()) {
      throw new IllegalArgumentException("Invalid extra service name");
    }
    if (cost < 0 || processingTime < 0) {
      throw new IllegalArgumentException("Cost and processing time must be non-negative");
    }
    _serviceName = serviceName.trim();
    _cost = cost;
    _processingTime = processingTime;
  }

  @Override
  public int getCost() {
    return super.getCost() + _cost;
  }

  @Override
  public int getDeliveryTime() {
    return super.getDeliveryTime() + _processingTime;
  }

  @Override
  public String getServicesSuffix() {
    return "+" + _serviceName + super.getServicesSuffix();
  }
}
