package erp.core.exception;

/**
 * Represents an error creating a new inventory item details in a company due to the
 * stock delta being below 0, negative stock is not allowed
 * InvalidStockCreatingException
 */
public class InvalidStockCreatingException extends Exception {
     
     @java.io.Serial
     private static final long serialVersionUID = 202607021200L;
   
     public InvalidStockCreatingException(String errorMessage) {
          super(errorMessage);
     }
   
     public InvalidStockCreatingException(String errorMessage, Throwable err) {
          super(errorMessage, err);
     }

}
