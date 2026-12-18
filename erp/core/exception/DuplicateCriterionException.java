package erp.core.exception;

/** Thrown when registering a search criterion key that already exists. */
public class DuplicateCriterionException extends Exception {
     private static final long serialVersionUID = 202607021200L;

     public DuplicateCriterionException(String term) {
          super("The criterion already exists: " + term);
     }
}
