package erp.core.exception;

/**
 * Thrown when a company does not currently supply a requested product.
 */
public class ProductNotSuppliedByCompanyException extends Exception {

  @java.io.Serial
  private static final long serialVersionUID = 202607021200L;

  private final int _companyId;
  private final int _productId;

  /**
   * Creates an exception indicating a product is not supplied by the company.
   *
   * @param companyId company identifier
   * @param productId product identifier
   */
  public ProductNotSuppliedByCompanyException(int companyId, int productId) {
    super("Company " + companyId + " does not supply product " + productId);
    _companyId = companyId;
    _productId = productId;
  }

  /** @return company identifier */
  public int getCompanyId() {
    return _companyId;
  }

  /** @return product identifier */
  public int getProductId() {
    return _productId;
  }
}
