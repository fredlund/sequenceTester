package mailbox;

import es.upm.babel.sequenceTester.*;

public class CreateMailbox extends ReturningCall<Mailbox> {
  public Mailbox execute() {
    return new Mailbox();
  }

  public String toString() {
    return "newMailbox()";
  }
}
