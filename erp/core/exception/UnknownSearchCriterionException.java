package erp.core.exception;

/** Thrown when a product search requests an unregistered criterion key. */
public class UnknownSearchCriterionException extends Exception {
     @java.io.Serial
     private static final long serialVersionUID = 202607021200L;

     public UnknownSearchCriterionException(String term) {
          super("Unknown Search Criterion: " + term);
     }
}
