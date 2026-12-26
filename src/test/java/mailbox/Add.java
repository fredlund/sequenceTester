package mailbox;

import es.upm.babel.sequenceTester.*;

/**
 * A side-effect free call, useful for exercising checkAlternatives and assertFail
 * without perturbing any shared state.
 */
public class Add extends ReturningCall<Integer> {
  private final int left;
  private final int right;

  public Add(int left, int right) {
    this.left = left;
    this.right = right;
  }

  public Integer execute() {
    return left + right;
  }

  public String toString() {
    return "add(" + left + "," + right + ")";
  }
}
