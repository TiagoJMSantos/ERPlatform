package erp.core.exception;

public class UnknownSearchCriterionException extends Exception {
     private static final long serialVersionUID = 202607021200L;

     public UnknownSearchCriterionException(String term) {
          super("Unknown Search Criterion: " + term);
     }
}
