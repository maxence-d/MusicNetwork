package com.MusicNetwork.reloaded;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;

import com.MusicNetwork.reloaded.gui.MusicNetworkGui;

import madeutils.MadeGlobalExceptionHandler;
import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MNMain {
	private static MadeLogger logger = MadeUtils.getLogger();

	public static void main(String[] args) {
		MadeUtils.setLogger(new MadeLogger());

		// System.setProperty("org.graphstream.ui.renderer", "org.graphstream.ui.j2dviewer.J2DGraphRenderer");

		Options options = new Options();

		Option input = new Option("css", "css", true, "css file path");
		input.setRequired(false);
		options.addOption(input);

		CommandLineParser parser = new DefaultParser();
		CommandLine cmd = null;

		try {
			cmd = parser.parse(options, args);
		} catch (Exception e) {
			logger.exception(e);
			System.exit(1);
		}

		String cssFilePath = cmd.getOptionValue("css");

		if (cssFilePath == null) {
			cssFilePath = "e:\\Software\\MusicNetwork\\MusicNetwork.css";
		}
		MNOptions.pathCss = cssFilePath;
		MNOptions.setBasePath("d:\\mn\\");

		MNKernel mnKernel = new MNKernel();

		// System.setProperty("gs.ui.renderer", "org.graphstream.ui.j2dviewer.J2DGraphRenderer");

		MadeGlobalExceptionHandler globalExceptionHandler = new MadeGlobalExceptionHandler(logger);
		Thread.setDefaultUncaughtExceptionHandler(globalExceptionHandler);

		MusicNetworkGui mn = new MusicNetworkGui(mnKernel);
		mn.run();
	}
}
