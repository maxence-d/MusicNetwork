package madeutils;

import java.util.Collection;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Simple utility class to be able to log parameterized strings without explicit
 * call of String.format, and also with implicit newline
 * 
 * @author uidt2932
 *
 */
public class MadeLogger {
	private final Logger logger;
	private final StringBuilder sb = new StringBuilder();

	public enum enumMode {
		DEBUG, NORMAL
	};

	public static enumMode mode = enumMode.DEBUG;

	public MadeLogger(String name) {
		logger = Logger.getLogger(name);
	}

	public MadeLogger() {
		logger = Logger.getLogger("Default");
	}

	public void debug(Object o) {
		if (mode == enumMode.DEBUG)
			logger.info("DBG: " + o.toString() + "\n");
	}

	public void debug(String s, Object... args) {
		if (mode == enumMode.DEBUG)
			logger.info("DBG: " + String.format(s + "\n", args));
	}

	public void exception(Throwable e) {
		logger.severe(stackToString(e) + "\n");
	}

	public void info(String s) {
		logger.info(s + "\n");
	}

	public void info(Object o) {
		logger.info(o.toString() + "\n");
	}

	public void info(String s, Object... args) {
		logger.info(String.format(s + "\n", args));
	}

	public void fine(String s) {
		logger.fine(s + "\n");
	}

	public void fine(Object o) {
		logger.fine(o.toString() + "\n");
	}

	public void fine(String s, Object... args) {
		logger.fine(String.format(s + "\n", args));
	}

	public void warning(String s) {
		logger.warning(s + "\n");
	}

	public void warning(String s, Object... args) {
		logger.warning(String.format(s + "\n", args));
	}

	public void severe(String s) {
		logger.severe(s + "\n");
	}

	public void severe(String s, Object... args) {
		logger.severe(String.format(s + "\n", args));
	}

	public void infoAppend(String s) {
		logger.info(s);
	}

	public void infoAppend(String s, Object... args) {
		logger.info(String.format(s, args));
	}

	public void warningAppend(String s) {
		logger.warning(s);
	}

	public void warningAppend(String s, Object... args) {
		logger.warning(String.format(s, args));
	}

	public void severeAppend(String s) {
		logger.severe(s);
	}

	public void severeAppend(String s, Object... args) {
		logger.severe(String.format(s, args));
	}

	public Logger getLogger() {
		return logger;
	}

	private String stackToString(Throwable e) {
		StringBuilder sb = new StringBuilder();
		sb.append(e.getClass().getCanonicalName() + "\n");
		sb.append("Exception cause:\n");
		sb.append(e.getCause() + "\n");
		sb.append("Exception message:\n");
		sb.append(e.getMessage() + "\n");
		sb.append("Exception trace:\n");
		for (StackTraceElement s : e.getStackTrace()) {
			sb.append(s.toString() + "\n");
		}
		this.sb.append(sb.toString());
		return sb.toString();
	}

	public void dump(Object o) {
		logger.severe(o.toString());
	}

	public void dump(Collection<?> collection) {
		for (Object o : collection)
			logger.severe(o.toString() + "\n");
	}

	public void dump(Map<? extends Object, ? extends Object> collection) {
		for (Map.Entry<?, ?> entry : collection.entrySet()) {
			logger.severe(entry.getKey() + ";" + entry.getValue() + "\n");
		}
	}

	public MadeLogger mute() {
		logger.setUseParentHandlers(false);

		return this;
	}

	public void printAllExceptions() {
		String s = sb.toString();
		if (s.length() > 0)
			logger.severe(sb.toString());
		else
			logger.info("No exception thrown during execution.");
	}

}
