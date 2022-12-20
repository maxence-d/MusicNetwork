package madeutils;

public class MadeGlobalExceptionHandler implements Thread.UncaughtExceptionHandler {

	private MadeLogger logger;

	public MadeGlobalExceptionHandler(MadeLogger logger) {
		this.logger = logger;
		logger.debug("UncaughtExceptionHandler installed.");
	}

	public void uncaughtException(Thread t, Throwable e) {
		logger.severe("Unhandled exception caugt!");
		logger.exception(e);
	}
}
