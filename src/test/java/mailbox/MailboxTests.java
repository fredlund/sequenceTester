package mailbox;

import es.upm.babel.sequenceTester.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the sequenceTester library built around a very simple blocking
 * resource (a one-slot mailbox). The aim is to be in the spirit of a realistic
 * concurrency exercise -- a shared resource with blocking operations, observed
 * in phases -- without being any real course exercise.
 */
@ExtendWith(HandleExceptions.class)
public class MailboxTests {
  private UnitTest test;

  // A value can be sent to, and received from, a mailbox without blocking.
  @Test
  public void sendThenReceive() {
    Mailbox mailbox = new CreateMailbox().assertGetReturnValue();
    new Send(mailbox, 5).assertReturns();
    SeqAssertions.assertEquals(5, new Receive(mailbox).assertUnblocks());
    SeqAssertions.assertEquals(0, new Size(mailbox).assertReturnsValue());
  }

  // A receive on an empty mailbox blocks, and is unblocked by a later send.
  // This is the cross-phase case: the call that unblocks was started earlier.
  @Test
  public void receiveBlocksUntilSend() {
    Mailbox mailbox = new CreateMailbox().assertGetReturnValue();
    Call<Integer> receive = new Receive(mailbox).assertBlocks();
    new Send(mailbox, 7).assertUnblocks(receive);
    SeqAssertions.assertEquals(7, receive);
  }

  // A send to a full mailbox blocks, and is unblocked by a later receive.
  @Test
  public void sendBlocksWhenFull() {
    Mailbox mailbox = new CreateMailbox().assertGetReturnValue();
    new Send(mailbox, 1).assertReturns();
    Call<Void> secondSend = new Send(mailbox, 2).assertBlocks();
    SeqAssertions.assertEquals(1, new Receive(mailbox).assertUnblocks(secondSend));
  }

  // Two receivers wait on an empty mailbox. A single send wakes exactly one of
  // them, but which one is not determined, so both outcomes are permitted.
  @Test
  public void exactlyOneReceiverWakes() {
    Mailbox mailbox = new CreateMailbox().assertGetReturnValue();
    Call<Integer> first = new Receive(mailbox);
    Call<Integer> second = new Receive(mailbox);
    Execute waiting = Execute.exec(first, second);
    SeqAssertions.assertUnblocks(waiting, List.of());

    Call<Void> send = new Send(mailbox, 9);
    Execute sending = Execute.exec(send);
    int winner = SeqAssertions.checkAlternatives(
        () -> {
          SeqAssertions.assertUnblocks(sending, List.of(send, first));
          SeqAssertions.assertEquals(9, first);
          second.assertIsBlocked();
        },
        () -> {
          SeqAssertions.assertUnblocks(sending, List.of(send, second));
          SeqAssertions.assertEquals(9, second);
          first.assertIsBlocked();
        });
    assertTrue(winner == 0 || winner == 1, "unexpected winning alternative " + winner);
  }

  // Exceptions raised by a call must be explicitly permitted.
  @Test
  public void exceptionIsObserved() {
    new Fail().assertRaisedException(IllegalStateException.class);
    SeqAssertions.assertThrown(IllegalStateException.class, new Fail().assertUnblocks());
  }

  // checkAlternatives reports which alternative won.
  @Test
  public void checkAlternativesPicksWinningIndex() {
    int winner = SeqAssertions.checkAlternatives(
        () -> new Add(2, 3).assertReturnsValue(6),
        () -> new Add(2, 3).assertReturnsValue(5));
    assertEquals(1, winner);
  }

  // A failed alternative must not leak the calls it executed into the test.
  @Test
  public void checkAlternativesDiscardsFailedBranch() {
    int before = test.getAllCalls().size();
    SeqAssertions.checkAlternatives(
        () -> new Add(1, 1).assertReturnsValue(99),
        () -> new Add(1, 1).assertReturnsValue(2));
    assertEquals(before + 1, test.getAllCalls().size());
  }

  // assertFail must not leave the embedded (intentionally failing) calls behind.
  @Test
  public void assertFailDiscardsItsBranch() {
    Mailbox mailbox = new CreateMailbox().assertGetReturnValue();
    int before = test.getAllCalls().size();
    SeqAssertions.assertFail(() -> new Receive(mailbox).assertReturns(), false);
    assertEquals(before, test.getAllCalls().size());
  }

  // assertFail fails if the embedded block does not fail.
  @Test
  public void assertFailDetectsUnexpectedSuccess() {
    SeqAssertions.assertFail(
        () -> SeqAssertions.assertFail(() -> { }, false),
        false);
  }

  // checkAlternatives fails the test if no alternative holds.
  @Test
  public void checkAlternativesFailureIsReported() {
    SeqAssertions.assertFail(
        () -> SeqAssertions.checkAlternatives(
            () -> Assertions.fail("first branch"),
            () -> Assertions.fail("second branch")),
        false);
  }

  @BeforeEach
  public void start(TestInfo testInfo) {
    test = new UnitTest(testInfo.getDisplayName());
  }

  @AfterEach
  public void finish() {
    test.finish();
    MailboxChecker.check(test.getHistory());
  }
}
