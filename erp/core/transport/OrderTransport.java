package erp.core.transport;

import java.io.Serializable;

/**
 * Component interface for order transport pricing, transit time, and description.
 */
public interface OrderTransport extends Serializable {

  /** @return total transport cost including any decorated services */
  int getCost();

  /** @return total transport and service time in days */
  int getDeliveryTime();

  /** @return base transport modality name */
  String getModalityName();

  /** @return formatted suffix of decorated services in reverse addition order */
  String getServicesSuffix();

  /** @return complete transport description (modality plus services) */
  default String getDescription() {
    return getModalityName() + getServicesSuffix();
  }
}
