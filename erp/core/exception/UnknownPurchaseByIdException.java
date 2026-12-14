package erp.core.exception;

/**
 * Thrown when a requested purchase identifier does not exist in the ERP.
 */
public class UnknownPurchaseByIdException extends Exception {

  @java.io.Serial
  private static final long serialVersionUID = 202607021200L;

  private final int _purchaseId;

  /**
   * Creates an exception for an unknown purchase identifier.
   *
   * @param purchaseId missing purchase identifier
   */
  public UnknownPurchaseByIdException(int purchaseId) {
    super("Unknown purchase: " + purchaseId);
    _purchaseId = purchaseId;
  }

  /** @return missing purchase identifier */
  public int getPurchaseId() {
    return _purchaseId;
  }
}
