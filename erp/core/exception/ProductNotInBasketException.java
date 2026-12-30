package erp.core.exception;

/**
 * Thrown when attempting a negative update on a product absent from the basket.
 */
public class ProductNotInBasketException extends Exception {

  @java.io.Serial
  private static final long serialVersionUID = 202607021200L;

  private final int _productId;

  /**
   * Creates an exception for a product missing from the basket.
   *
   * @param productId product identifier not in the basket
   */
  public ProductNotInBasketException(int productId) {
    super("Product " + productId + " is not in the basket");
    _productId = productId;
  }

  /** @return product identifier */
  public int getProductId() {
    return _productId;
  }
}
