package erp.core.transport;

import erp.core.ExtraService;

/**
 * Concrete Decorator adding an {@link ExtraService}'s cost, time, and label.
 */
public class ExtraServiceDecorator extends TransportDecorator {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final ExtraService _service;

  /**
   * Decorates a transport component with an additional service.
   *
   * @param wrapped underlying transport component
   * @param service additional service to apply
   */
  public ExtraServiceDecorator(OrderTransport wrapped, ExtraService service) {
    super(wrapped);
    if (service == null) {
      throw new IllegalArgumentException("Extra service cannot be null");
    }
    _service = service;
  }

  @Override
  public int getCost() {
    return super.getCost() + _service.getCost();
  }

  @Override
  public int getDeliveryTime() {
    return super.getDeliveryTime() + _service.getProcessingTime();
  }

  @Override
  public String getServicesSuffix() {
    return "+" + _service.getName() + super.getServicesSuffix();
  }
}
