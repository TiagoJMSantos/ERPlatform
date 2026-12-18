package erp.core.transport;

/**
 * Null-Object transport component representing an unselected shipping modality.
 */
public class NoTransport implements OrderTransport {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  @Override
  public int getCost() {
    return 0;
  }

  @Override
  public int getDeliveryTime() {
    return 0;
  }

  @Override
  public String getModalityName() {
    return "SEM TRANSPORTE";
  }

  @Override
  public String getServicesSuffix() {
    return "";
  }

  @Override
  public String toString() {
    return getModalityName();
  }
}
