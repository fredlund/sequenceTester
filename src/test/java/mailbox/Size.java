package mailbox;

import es.upm.babel.sequenceTester.*;

public class Size extends ReturningCall<Integer> {
  private final Mailbox mailbox;

  public Size(Mailbox mailbox) {
    this.mailbox = mailbox;
  }

  public Integer execute() {
    return mailbox.size();
  }

  public String toString() {
    return "size()";
  }
}
