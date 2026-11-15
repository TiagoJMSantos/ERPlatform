package erp.core.exception;

/**
 * Represents an error indicating that the Category attempted to use in the registration of a product
 * is not known by the system
 */
public class UnknownCategoryException extends Exception {

  @java.io.Serial
  private static final long serialVersionUID = 202607021200L;

  public UnknownCategoryException(String errorMessage) {
    super(errorMessage);
  }

  public UnknownCategoryException(String errorMessage, Throwable err) {
    super(errorMessage, err);
  }
  
}
