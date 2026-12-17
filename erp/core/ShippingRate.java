package erp.core;

import erp.core.transport.OrderTransport;
import java.io.Serializable;

/**
 * Represents a transport modality rate with its tariff cost and transit time.
 */
public class ShippingRate implements OrderTransport, Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final String _modality;
  private final int _cost;
  private final int _shippingTime;

  /**
   * Creates a shipping rate for a transport modality.
   *
   * @param modality transport modality name
   * @param cost tariff cost in monetary units
   * @param shippingTime transit duration in days
   * @throws IllegalArgumentException if arguments are invalid
   */
  public ShippingRate(String modality, int cost, int shippingTime) {
    if (modality == null || modality.trim().isEmpty()) {
      throw new IllegalArgumentException("Invalid transport modality name");
    }
    if (cost < 0 || shippingTime < 0) {
      throw new IllegalArgumentException("Cost and shipping time must be non-negative");
    }
    _modality = modality.trim();
    _cost = cost;
    _shippingTime = shippingTime;
  }

  /** @return transport modality name */
  public String getModality() {
    return _modality;
  }

  /** @return tariff cost */
  public int getCost() {
    return _cost;
  }

  /** @return transit time in days */
  public int getShippingTime() {
    return _shippingTime;
  }

  @Override
  public int getDeliveryTime() {
    return _shippingTime;
  }

  @Override
  public String getModalityName() {
    return _modality;
  }

  @Override
  public String getServicesSuffix() {
    return "";
  }

  /** @return transport modality identifier */
  @Override
  public String toString() {
    return _modality;
  }
}
