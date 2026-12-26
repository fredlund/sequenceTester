package mailbox;

import es.upm.babel.sequenceTester.*;

public class Fail extends VoidCall {
  public Fail() {
  }

  public void execute() {
    throw new IllegalStateException("intentional failure");
  }

  public String toString() {
    return "fail()";
  }
}
