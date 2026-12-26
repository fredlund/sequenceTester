package es.upm.babel.sequenceTester;

/**
 * Represents a call to an API which may block.
 * Note that this class is meant to be extended by commands which returns a value,
 * i.e., are non-void.
 */
public abstract class ReturningCall<V> extends Call<V> {
  @Override
  final void toTry() throws Throwable {
    setReturnValue(execute());
  }

  /**
   * Performs the actions of the call.
   */
  abstract public V execute() throws Throwable;
}
