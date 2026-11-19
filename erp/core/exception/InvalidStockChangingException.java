package erp.core.exception;

/**
 * Represents an error caused by trying to remove more stock than product already has
 * InvalidStockChangingException
 */
public class InvalidStockChangingException extends Exception {
     
     @java.io.Serial
     private static final long serialVersionUID = 202607021200L;
   
     public InvalidStockChangingException(String errorMessage) {
          super(errorMessage);
     }
   
     public InvalidStockChangingException(String errorMessage, Throwable err) {
          super(errorMessage, err);
     }

}
