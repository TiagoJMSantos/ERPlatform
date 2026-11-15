package erp.core.exception;

/**
 * Represents an error indicating that a given entry does not follow the textual
 * format associated with the type of the domain entity it describes.
 */
public class UnknownCategoryException extends Exception {

  @java.io.Serial
  private static final long serialVersionUID = 202607021200L;

  private final String _entrySpecification;
  
  public UnknownCategoryException(String entrySpecification) {
    _entrySpecification = entrySpecification;
  }
  
  public UnknownCategoryException(String entrySpecification, Exception cause) {
    super(cause);
    _entrySpecification = entrySpecification;
  }
  
  public String getEntrySpecification() {
    return _entrySpecification;
  }
}
