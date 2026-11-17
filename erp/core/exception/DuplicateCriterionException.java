package erp.core.exception;

public class DuplicateCriterionException extends Exception {
     public DuplicateCriterionException(String term) {
          super("The criterion already exists: " + term);
     }
}
