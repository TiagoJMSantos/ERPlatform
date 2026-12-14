package erp.core.basket;

import erp.core.company.InventoryItemDetails;
import erp.core.product.Product;
import java.io.Serializable;
import java.util.Locale;

/**
 * Represents one product line kept in a shopping basket.
 */
public class BasketItem implements Serializable {

  @java.io.Serial
  private static final long serialVersionUID = 202608261200L;

  private final InventoryItemDetails _suppliedProduct;
  private int _quantity;

  /**
   * Creates a basket line linked to a company's inventory entry.
   *
   * @param suppliedProduct company's inventory entry for the product
   * @param quantity initial positive quantity in the basket
   * @throws IllegalArgumentException if arguments are invalid
   */
  public BasketItem(InventoryItemDetails suppliedProduct, int quantity) {
    if (suppliedProduct == null || quantity <= 0) {
      throw new IllegalArgumentException("Invalid basket item arguments");
    }
    _suppliedProduct = suppliedProduct;
    _quantity = quantity;
  }

  /** @return associated company inventory entry */
  public InventoryItemDetails getSuppliedProduct() {
    return _suppliedProduct;
  }

  /** @return product represented by this basket line */
  public Product getProduct() {
    return _suppliedProduct.getProduct();
  }

  /** @return current quantity in the basket */
  public int getQuantity() {
    return _quantity;
  }

  /** @param quantity new positive quantity */
  public void setQuantity(int quantity) {
    if (quantity <= 0) {
      throw new IllegalArgumentException("Basket item quantity must be positive");
    }
    _quantity = quantity;
  }

  /**
   * Adjusts quantity by a delta and returns the resulting quantity.
   *
   * @param delta positive or negative delta
   * @return resulting quantity (clamped at 0)
   */
  public int update(int delta) {
    _quantity = Math.max(0, _quantity + delta);
    return _quantity;
  }

  /** @return current selling unit price practiced by the company */
  public double getUnitPrice() {
    return _suppliedProduct.price();
  }

  /** @return current total price for this line */
  public double getLineTotal() {
    return getUnitPrice() * _quantity;
  }

  /** @return basket line in display format */
  @Override
  public String toString() {
    Product product = getProduct();
    return product.getId()
        + " - "
        + product.getName()
        + " - "
        + _quantity
        + " - "
        + String.format(Locale.ROOT, "%.2f", getUnitPrice())
        + " - "
        + String.format(Locale.ROOT, "%.2f", getLineTotal());
  }
}
