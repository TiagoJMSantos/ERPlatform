package erp.core.exception;

/**
 * Represents an error caused by the price multiplier given being below 0
 * InvalidPriceMultiplierException
 */
public class InvalidPriceMultiplierException extends Exception {
     
     @java.io.Serial
     private static final long serialVersionUID = 202607021200L;
   
     public InvalidPriceMultiplierException(String errorMessage) {
          super(errorMessage);
     }
   
     public InvalidPriceMultiplierException(String errorMessage, Throwable err) {
          super(errorMessage, err);
     }

}
