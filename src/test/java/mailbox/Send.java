package mailbox;

import es.upm.babel.sequenceTester.*;

public class Send extends VoidCall {
  private final Mailbox mailbox;
  private final int value;

  public Send(Mailbox mailbox, int value) {
    this.mailbox = mailbox;
    this.value = value;
  }

  public void execute() {
    mailbox.send(value);
  }

  public String toString() {
    return "send(" + value + ")";
  }
}
