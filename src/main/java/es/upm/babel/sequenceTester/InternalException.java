package es.upm.babel.sequenceTester;

class InternalException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  private final UnitTest.ErrorLocation errorLocation;

  public InternalException(String msg, UnitTest.ErrorLocation errorLocation) {
    super(msg);
    this.errorLocation = errorLocation;
  }

  public UnitTest.ErrorLocation getErrorLocation() {
    return errorLocation;
  }
}
