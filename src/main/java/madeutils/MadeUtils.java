package madeutils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;

/*

012345678
substring

substring.length = 9

// inclusive
substring(0) -> substring
substring(1) -> ubstring
substring(7) -> ng
substring(8) -> g
substring(9) ->
substring(10) ->  Exception


substring(0,0) ->
substring(0,1) -> s
substring(0,8) -> substrin
substring(0,9) -> substring
substring(0,10) -> Exception
substring(8,8) ->
substring(8,9) -> g

 */
public class MadeUtils {

	private static MadeLogger logger;

	public static void setLogger(MadeLogger logger) {
		MadeUtils.logger = logger;
	}

	public static MadeLogger getLogger() {
		if (MadeUtils.logger == null)
			MadeUtils.logger = new MadeLogger();
		return MadeUtils.logger;
	}

	public static List<Path> getAllFilesInDir(String path) {
		if (Files.exists(Paths.get(path)) == false) {
			logger.severe("Path does not exists: %s", path);
			return new ArrayList<>();
		}
		try {
			List<Path> files = Files.list(Paths.get(path)).filter(Files::isRegularFile).collect(Collectors.toList());
			return files;
		} catch (Exception e) {
			logger.exception(e);
		}
		return new ArrayList<>();
	}

	public static List<Path> getAllFilesInDir(Path path) {
		return getAllFilesInDir(path.toString());
	}

	public static List<Path> getAllFilesInDirRecursive(Path path) {
		return getAllFilesInDirRecursive(path.toString());
	}

	public static List<Path> getAllFilesInDirRecursive(String path) {
		if (Files.exists(Paths.get(path)) == false) {
			logger.severe("Path does not exists: %s", path);
			return new ArrayList<>();
		}
		try {
			List<Path> files = Files.walk(Paths.get(path)).filter(Files::isRegularFile).collect(Collectors.toList());
			return files;
		} catch (Exception e) {
			logger.exception(e);
		}
		return new ArrayList<>();
	}

	public static List<Path> getEverythingInDir(String path) {
		if (Files.exists(Paths.get(path)) == false) {
			logger.severe("Path does not exists: %s", path);
			return new ArrayList<>();
		}
		try {
			List<Path> files = Files.list(Paths.get(path)).collect(Collectors.toList());
			return files;
		} catch (Exception e) {
			logger.exception(e);
		}
		return new ArrayList<>();
	}

	public static List<Path> getAllSubDirsRecursive(String path) {
		if (Files.exists(Paths.get(path)) == false) {
			logger.severe("Path does not exists: %s", path);
			return new ArrayList<>();
		}

		try {
			List<Path> files = Files.walk(Paths.get(path)).filter(Files::isDirectory).collect(Collectors.toList());
			files.remove(Paths.get(path));
			return files;
		} catch (Exception e) {
			logger.exception(e);
		}
		return null;

	}

	public static List<Path> getAllSubDirs(String path) {
		if (Files.exists(Paths.get(path)) == false) {
			logger.severe("Path does not exists: %s", path);
			return new ArrayList<>();
		}

		try {
			List<Path> files = Files.list(Paths.get(path)).filter(Files::isDirectory).collect(Collectors.toList());
			return files;
		} catch (Exception e) {
			logger.exception(e);
		}
		return new ArrayList<>();

	}

	public static void writeFile(String filename, Collection<String> string) {

		StringBuilder sb = new StringBuilder();
		string.forEach(item -> sb.append(item + "\n"));
		writeFile(filename, sb.toString());
	}

	public static boolean writeFile(String filename, String string) {
		logger.info("Writing file %s...", filename);

		boolean isError = false;
		new File(new File(filename).getParent()).mkdirs();
		BufferedWriter bufferedWriter = null;
		try {
			bufferedWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8));
			bufferedWriter.write(string);
		} catch (IOException e) {
			e.printStackTrace();
			isError = true;
		} finally {

			try {
				if (bufferedWriter != null) {
					bufferedWriter.flush();
					bufferedWriter.close();
				}
			} catch (IOException e) {
				e.printStackTrace();
				isError = true;
			}
		}
		logger.info("DONE Writing file %s...", filename);
		return isError == false;
	}

	/**
	 * Read a file to List<String>; returns NULL if the file does not exist
	 * 
	 * @param  path
	 * @return
	 * @throws Exception
	 */

	public static List<String> readFile(File file) {
		return readFile(file.getPath());
	}

	public static List<String> readFile(Path path) {
		return readFile(path.toString());
	}

	public static List<String> readFile(String path) {
		return readFile(path, false);
	}

	public static List<String> readFile(String path, boolean ansi) {

		boolean filePresent = false;
		List<String> fileContent = new ArrayList<String>();
		// logger.info("Trying to read file %s", path);

		/* Read the CSV and make a map os OsTask:ResponseTime */
		BufferedReader bufferedReader = null;
		try {

			File f = new File(path);
			filePresent = f.exists();

			String location = f.getAbsolutePath();
			if (filePresent == true) {
				if (ansi) {
					bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(path)));
				} else {
					bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(path), "UTF8"));
				}
				String line = bufferedReader.readLine();
				while (line != null) {
					/* continue reading */
					fileContent.add(line);
					line = bufferedReader.readLine();
				}
				bufferedReader.close();

				// logger.info(String.format("File read successfully", path));
			} else {
				logger.severe(String.format("File %s not found", location));
			}
		} catch (Exception e) {
			try {
				if (bufferedReader != null) {
					bufferedReader.close();
				}
			} catch (IOException e2) {
				logger.exception(e2);
			}
			logger.exception(e);
		}

		return fileContent;
	}

	public static String readFileAsString(Path path) {
		return readFileAsString(path.toString());
	}

	public static String readFileAsString(String path) {

		StringBuilder sb = new StringBuilder();
		for (String s : readFile(path)) {
			sb.append(s + System.lineSeparator());
		}
		return sb.toString();
	}

	public static void deleteEmptyDirs(String path) {

		// delete all empty dirs

		int numOfDirs;

		do {
			List<Path> allSubDirs = MadeUtils.getAllSubDirsRecursive(path);
			numOfDirs = allSubDirs.size();
			for (Path dir : allSubDirs) {
				List<Path> files = MadeUtils.getEverythingInDir(dir.toString());
				if (files.isEmpty()) {
					logger.info("Deleting %s", dir);
					try {
						FileUtils.deleteDirectory(new File(dir.toString()));
					} catch (IOException e) {
						logger.exception(e);
					}
				}
			}
		} while (numOfDirs != MadeUtils.getAllSubDirsRecursive(path).size());

	}

	public static <K, V extends Comparable<? super V>> Map<K, V> sortByValue(Map<K, V> map) {
		List<Entry<K, V>> list = new ArrayList<>(map.entrySet());
		list.sort(Entry.comparingByValue());

		Map<K, V> result = new LinkedHashMap<>();
		for (Entry<K, V> entry : list) {
			result.put(entry.getKey(), entry.getValue());
		}

		return result;
	}

	public static <K, V extends Comparable<? super V>> Map<K, V> sortByValueDescending(Map<K, V> map) {
		List<Entry<K, V>> list = new ArrayList<>(map.entrySet());
		list.sort(Entry.comparingByValue());

		Map<K, V> result = new LinkedHashMap<>();
		for (int i = list.size() - 1; i >= 0; i--) {
			Entry<K, V> entry = list.get(i);
			result.put(entry.getKey(), entry.getValue());
		}

		return result;
	}

	public static String removeLastCharIf(String s, String c) {
		if (s.length() > 1) {
			if (s.charAt(s.length() - 1) + "" == c) {
				s = s.substring(0, s.length() - 1);
			}
		}
		return s;
	}

	public static void awaitTerminationAfterShutdown(ExecutorService threadPool) {
		threadPool.shutdown();
		try {
			if (!threadPool.awaitTermination(60, TimeUnit.SECONDS)) {
				threadPool.shutdownNow();
			}
		} catch (InterruptedException ex) {
			threadPool.shutdownNow();
			Thread.currentThread().interrupt();
		}
	}

}
