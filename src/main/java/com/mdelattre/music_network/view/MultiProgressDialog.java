package com.mdelattre.music_network.view;

import java.awt.Frame;
import java.awt.GridLayout;

import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

public class MultiProgressDialog extends JDialog {

	private final JProgressBar bar1 = new JProgressBar(0, 100);
	private final JProgressBar bar2 = new JProgressBar(0, 100);
	private final JProgressBar bar3 = new JProgressBar(0, 100);
	private final JProgressBar bar4 = new JProgressBar(0, 100);

	private final JLabel label1 = new JLabel();
	private final JLabel label2 = new JLabel();
	private final JLabel label3 = new JLabel();
	private final JLabel label4 = new JLabel();

	public MultiProgressDialog(Frame parent) {
		super(parent, "Loading...", false);

		var panel = new JPanel(new GridLayout(0, 1, 5, 5));

		panel.add(label1);
		panel.add(bar1);

		panel.add(label2);
		panel.add(bar2);

		panel.add(label3);
		panel.add(bar3);

		panel.add(label4);
		panel.add(bar4);

		setContentPane(panel);
		setSize(350, 200);
		setLocationRelativeTo(parent);
	}

	public void setBar1(String label, int max, int value) {
		label1.setText(label);
		bar1.setMaximum(max);
		bar1.setValue(value);
	}

	public void setBar2(String label, int max, int value) {
		label2.setText(label);
		bar2.setMaximum(max);
		bar2.setValue(value);
	}

	public void setBar3(String label, int max, int value) {
		label3.setText(label);
		bar3.setMaximum(max);
		bar3.setValue(value);
	}

	public void setBar4(String label, int max, int value) {
		label4.setText(label);
		bar4.setMaximum(max);
		bar4.setValue(value);
	}

	public void incBar1() {
		bar1.setValue(bar1.getValue() + 1);
	}

	public void incBar2() {
		bar2.setValue(bar2.getValue() + 1);
	}

	public void incBar3() {
		bar3.setValue(bar3.getValue() + 1);
	}

	public void incBar4() {
		bar4.setValue(bar4.getValue() + 1);
	}
}
