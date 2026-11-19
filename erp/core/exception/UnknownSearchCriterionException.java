package erp.core.exception;

public class UnknownSearchCriterionException extends Exception {
     public UnknownSearchCriterionException(String term) {
          super("Unknown Search Criterion: " + term);
     }
}
