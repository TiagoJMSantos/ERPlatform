package erp.core.exception;

/**
 * Thrown when company inventory is insufficient for a requested product quantity.
 */
public class InsufficientInventoryException extends Exception {

  @java.io.Serial
  private static final long serialVersionUID = 202607021200L;

  private final int _productId;

  /**
   * Creates an exception for insufficient product inventory.
   *
   * @param productId product identifier with insufficient stock
   */
  public InsufficientInventoryException(int productId) {
    super("Insufficient inventory for product " + productId);
    _productId = productId;
  }

  /** @return product identifier */
  public int getProductId() {
    return _productId;
  }
}
