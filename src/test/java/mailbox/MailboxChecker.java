package mailbox;

import java.util.List;

import es.upm.babel.sequenceTester.*;

/**
 * The checker for the mailbox example. Its job is to enforce the orderings of
 * calls that this example permits, independently of whether the individual
 * library assertions in a test happen to pass. This is what protects a
 * (possibly handwritten) test from exercising the resource in an illegal order.
 *
 * The permitted orderings for a one-slot mailbox are:
 *   1. the test starts by creating the mailbox with a single call;
 *   2. Send, Receive and Size are only issued once the mailbox exists;
 *   3. the mailbox holds at most one value, so the operations that actually take
 *      effect (i.e. the calls that unblock) may never receive from an empty
 *      mailbox nor overflow it.
 *
 * Tests that do not touch the mailbox (for instance tests of the library itself)
 * are not subject to these orderings and are ignored.
 */
public class MailboxChecker {
  private static final int CAPACITY = 1;

  public static void check(List<Execute> history) {
    if (!usesMailbox(history)) return;

    boolean created = false;
    int occupancy = 0;
    for (int index = 0; index < history.size(); index++) {
      Execute execute = history.get(index);
      List<Call<?>> calls = execute.getCalls();

      for (Call<?> call : calls) {
        if (call instanceof CreateMailbox) {
          if (index != 0 || calls.size() != 1)
            UnitTest.failTestSyntax("the mailbox must be created by a single first command");
          if (created)
            UnitTest.failTestSyntax("the mailbox is created more than once");
          created = true;
        } else if (call instanceof Send || call instanceof Receive || call instanceof Size) {
          if (!created)
            UnitTest.failTestSyntax("mailbox operation "+call+" used before the mailbox is created");
        }
      }

      // Apply the effect of the operations that took effect in this phase.
      int delta = 0;
      for (Call<?> call : execute.getUnblockedCalls()) {
        if (call instanceof Send) delta++;
        else if (call instanceof Receive) delta--;
      }
      occupancy += delta;
      if (occupancy < 0)
        UnitTest.failTestSyntax("a receive unblocked while the mailbox was empty");
      if (occupancy > CAPACITY)
        UnitTest.failTestSyntax("the mailbox overflowed to "+occupancy+" items");
    }
  }

  private static boolean usesMailbox(List<Execute> history) {
    for (Execute execute : history)
      for (Call<?> call : execute.getCalls())
        if (call instanceof CreateMailbox || call instanceof Send
            || call instanceof Receive || call instanceof Size)
          return true;
    return false;
  }
}
