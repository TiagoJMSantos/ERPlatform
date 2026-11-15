package erp.core.exception;

/**
 * Represents an error that indicates that the Product with the given id does not exist in the system
 * UnknownProductByIdException
 */
public class UnknownProductByIdException extends Exception {

     @java.io.Serial
     private static final long serialVersionUID = 202607021200L;

     public UnknownProductByIdException(String errorMessage) {
          super(errorMessage);
     }

     public UnknownProductByIdException(String errorMessage, Throwable err) {
          super(errorMessage, err);
     }
  
}
