package erp.core.exception;

/**
 * Represents an error indicating that the company with the given id does not exist
 */
public class UnknownClientByEmailException extends Exception {

  @java.io.Serial
  private static final long serialVersionUID = 202607021200L;

  public UnknownClientByEmailException(String errorMessage) {
    super(errorMessage);
  }

  public UnknownClientByEmailException(String errorMessage, Throwable err) {
    super(errorMessage, err);
  }
  
}
