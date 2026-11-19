package erp.core.exception;

public class DuplicateClientException extends Exception {

     @java.io.Serial
     private static final long serialVersionUID = 202607021200L;
   
     public DuplicateClientException(String errorMessage) {
       super(errorMessage);
     }
   
     public DuplicateClientException(String errorMessage, Throwable err) {
       super(errorMessage, err);
     }
     
}
