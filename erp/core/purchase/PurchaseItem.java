package erp.core.purchase;

import java.io.Serializable;
import java.util.Locale;
import erp.core.product.Product;

/**
 * Represents one fixed-price product line in a completed purchase.
 */
public class PurchaseItem implements Serializable, Comparable<PurchaseItem> {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final Product _product;
  private final int _amount;
  private final double _unitPrice;

  /**
   * Creates a purchase line with a fixed unit price.
   *
   * @param product purchased product
   * @param amount purchased quantity (must be positive)
   * @param unitPrice fixed unit selling price at checkout
   * @throws IllegalArgumentException if any argument is out of bounds
   */
  public PurchaseItem(Product product, int amount, double unitPrice) {
    if (product == null || amount <= 0 || unitPrice < 0) {
      throw new IllegalArgumentException("Invalid purchase item arguments");
    }
    _product = product;
    _amount = amount;
    _unitPrice = unitPrice;
  }

  /** @return purchased product */
  public Product getProduct() {
    return _product;
  }

  /** @return purchased product identifier */
  public int getProductId() {
    return _product.getId();
  }

  /** @return base delivery time of the product */
  public int getBaseDeliveryTime() {
    return _product.getBaseDeliveryTime();
  }

  /** @return purchased quantity */
  public int getAmount() {
    return _amount;
  }

  /** @return fixed unit price */
  public double getUnitPrice() {
    return _unitPrice;
  }

  /** @return total line price without intermediate rounding */
  public double calculateTotalPrice() {
    return _unitPrice * _amount;
  }

  @Override
  public int compareTo(PurchaseItem other) {
    return Integer.compare(getProductId(), other.getProductId());
  }

  /** @return purchase item line in display format */
  @Override
  public String toString() {
    return _product.getId()
        + " - "
        + _product.getName()
        + " - "
        + _amount
        + " - "
        + String.format(Locale.ROOT, "%.2f", _unitPrice)
        + " - "
        + String.format(Locale.ROOT, "%.2f", calculateTotalPrice());
  }
}
