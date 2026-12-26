package mailbox;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * A tiny single-slot mailbox, used to exercise the sequenceTester library with a
 * deliberately simple blocking resource. Sending to a full mailbox blocks until a
 * slot becomes free; receiving from an empty mailbox blocks until a value is
 * available.
 */
public class Mailbox {
  private final Deque<Integer> slots = new ArrayDeque<>();

  public synchronized void send(int value) {
    while (!slots.isEmpty()) {
      try { wait(); } catch (InterruptedException exc) { throw new RuntimeException(exc); }
    }
    slots.addLast(value);
    notifyAll();
  }

  public synchronized int receive() {
    while (slots.isEmpty()) {
      try { wait(); } catch (InterruptedException exc) { throw new RuntimeException(exc); }
    }
    int value = slots.removeFirst();
    notifyAll();
    return value;
  }

  public synchronized int size() {
    return slots.size();
  }
}
