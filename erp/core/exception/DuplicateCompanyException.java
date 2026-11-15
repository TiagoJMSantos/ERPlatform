package erp.core.exception;

/**
 * Represents an error indicating that the Company already exists in the ERP system
 * and thus cannot be added
 */
public class DuplicateCompanyException extends Exception {

  @java.io.Serial
  private static final long serialVersionUID = 202607021200L;

  public DuplicateCompanyException(String errorMessage) {
    super(errorMessage);
  }

  public DuplicateCompanyException(String errorMessage, Throwable err) {
    super(errorMessage, err);
  }
  
}
