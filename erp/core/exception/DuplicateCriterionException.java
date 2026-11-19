package erp.core.exception;

public class DuplicateCriterionException extends Exception {
     private static final long serialVersionUID = 202607021200L;

     public DuplicateCriterionException(String term) {
          super("The criterion already exists: " + term);
     }
}
