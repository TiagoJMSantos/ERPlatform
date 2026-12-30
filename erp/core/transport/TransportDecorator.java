package erp.core.transport;

/**
 * Abstract Decorator over an {@link OrderTransport} component.
 */
public abstract class TransportDecorator implements OrderTransport {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final OrderTransport _wrapped;

  /**
   * Wraps an existing transport component.
   *
   * @param wrapped transport component to decorate
   */
  protected TransportDecorator(OrderTransport wrapped) {
    if (wrapped == null) {
      throw new IllegalArgumentException("Wrapped transport cannot be null");
    }
    _wrapped = wrapped;
  }

  /** @return wrapped transport component */
  protected OrderTransport getWrapped() {
    return _wrapped;
  }

  @Override
  public int getCost() {
    return _wrapped.getCost();
  }

  @Override
  public int getDeliveryTime() {
    return _wrapped.getDeliveryTime();
  }

  @Override
  public String getModalityName() {
    return _wrapped.getModalityName();
  }

  @Override
  public String getServicesSuffix() {
    return _wrapped.getServicesSuffix();
  }
}
