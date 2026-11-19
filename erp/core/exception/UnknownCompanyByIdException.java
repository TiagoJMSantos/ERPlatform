package erp.core.exception;

/**
 * Represents an error indicating that the company with the given id does not exist
 */
public class UnknownCompanyByIdException extends Exception {

  @java.io.Serial
  private static final long serialVersionUID = 202607021200L;

  public UnknownCompanyByIdException(String errorMessage) {
    super(errorMessage);
  }

  public UnknownCompanyByIdException(String errorMessage, Throwable err) {
    super(errorMessage, err);
  }
  
}
