package erp.core;

import erp.core.exception.*;
import java.util.Collection;
import java.io.IOException;
import java.io.Serializable;
import erp.core.client.*;
import erp.core.company.*;
import erp.core.product.*;
import erp.core.purchase.*;
import erp.core.basket.*;

/**
 * The whole ERP system: holds all the state and the domain logic.
 */
class Erp implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private int _nextCompanyId;
  private int _nextProductId;
  private int _nextPurchaseId;
  private Collection<Company> _companies;
  private Collection<Client> _clients;
  private Collection<Product> _products;
  private Collection<Purchase> _purchases;
  private Collection<Category> _categories;


  public Erp() {
    this._nextCompanyId = 1;
    this._nextProductId = 1;
    this._nextPurchaseId = 1;
  }

  /**
   * Read text input file at the beginning of the program and populates the
   * the state of this application with the domain entities represented in the text file.
   * 
   * @param filename name of the text input file to process
   * @throws UnrecognizedEntryException if some entry is not correct
   * @throws IOException if there is an IO erro while processing the text file
   **/
  void importFile(String filename) throws UnrecognizedEntryException, IOException
                       /* FIXME maybe other exceptions */ {
    //FIXME implement method
  }
}
