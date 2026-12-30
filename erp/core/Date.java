package erp.core;

import java.io.Serializable;

/**
 * Represents the system calendar date, starting at day 1.
 */
public class Date implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private int _currentDate;

  /**
   * Constructs a date initialized to day 1.
   */
  public Date() {
    _currentDate = 1;
  }

  /** @return current system day */
  public int currentDate() {
    return _currentDate;
  }

  /** Advances the current date by one day. */
  void advanceDate() {
    _currentDate++;
  }
}
