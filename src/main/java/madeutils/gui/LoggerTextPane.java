package madeutils.gui;

import java.awt.Color;
import java.awt.SystemColor;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

public class LoggerTextPane extends JScrollPane {

	private JTextPane textPane;

	/**
	 * Create the panel.
	 */
	public LoggerTextPane() {

		textPane = new JTextPane();
		textPane.setEditable(false);
		this.setViewportView(textPane);

	}

	/**
	 * Redirects a Logger to a TextPane with a standard formatting.
	 * 
	 * @param logger
	 * @param textPane
	 */
	private void redirectLoggerToTextPane(final Logger logger, final JTextPane textPane) {
		final SimpleAttributeSet styleLogNormal = new SimpleAttributeSet();
		final SimpleAttributeSet styleLogWarning = new SimpleAttributeSet();
		final SimpleAttributeSet styleLogError = new SimpleAttributeSet();

		StyleConstants.setItalic(styleLogWarning, true);
		StyleConstants.setForeground(styleLogWarning, Color.RED);

		StyleConstants.setBold(styleLogError, true);
		StyleConstants.setForeground(styleLogError, Color.RED);

		logger.addHandler(new Handler() {
			@Override
			public void publish(LogRecord record) {
				try {
					StyledDocument doc = textPane.getStyledDocument();

					if (record.getLevel() == java.util.logging.Level.INFO) {
						doc.insertString(doc.getLength(), record.getMessage(), styleLogNormal);
					} else if (record.getLevel() == java.util.logging.Level.WARNING) {
						doc.insertString(doc.getLength(), record.getMessage(), styleLogWarning);
					} else if (record.getLevel() == java.util.logging.Level.SEVERE) {
						doc.insertString(doc.getLength(), record.getMessage(), styleLogError);
					} else {
						doc.insertString(doc.getLength(), record.getMessage(), styleLogNormal);
					}
					textPane.setCaretPosition(doc.getLength());
				} catch (BadLocationException e) {
				}
				textPane.repaint();
			}

			@Override
			public void flush() {
				// TODO Auto-generated method stub
			}

			@Override
			public void close() throws SecurityException {
				// TODO Auto-generated method stub
			}
		});

	}

	public LoggerTextPane setLogger(Logger logger) {
		textPane.setBackground(SystemColor.info);
		redirectLoggerToTextPane(logger, textPane);
		logger.info("Connected to " + logger.getName() + System.lineSeparator());
		return this;
	}

}
