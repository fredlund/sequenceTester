package mailbox;

import es.upm.babel.sequenceTester.*;

public class Receive extends ReturningCall<Integer> {
  private final Mailbox mailbox;

  public Receive(Mailbox mailbox) {
    this.mailbox = mailbox;
  }

  public Integer execute() {
    return mailbox.receive();
  }

  public String toString() {
    return "receive()";
  }
}
