package madeutils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * This class provides a routine to load options via reflection, so that adding new options is easy. All options are available via static interfaces.
 * @author uidt2932
 *
 */
public class MadeOptions
{
	private static MadeLogger logger ;
	public static void setLogger(MadeLogger logger)
	{
		MadeOptions.logger = logger;
	}
	/* List of options along with default value */
	private static String descriptionFileName = "rte_tester_description.xml";
	private static Integer timeout = 600;
	private static Boolean deleteCopyProjectsOnStart = true;

	public static Integer getTimeout()
	{
		return timeout;
	}

	public static String getDescriptionFileName()
	{
		return descriptionFileName;
	}

	public static Boolean getDeleteCopyProjectsOnStart()
	{
		return deleteCopyProjectsOnStart;
	}

	/* Load routine using reflection (for each option found, try to find a field with the same name and replace the value) */
	public static void load(String pathOptionsFile)
	{
		List<String> fileContent = null;
		try
		{
			fileContent = MadeUtils.readFile(pathOptionsFile);
		}
		catch (Exception e)
		{
			logger.exception(e);
			return;
		}

		if (fileContent == null)
		{
			logger.warning("Option file not found (%s)", pathOptionsFile);
		}
		else
		{
			Map<String, Field> allFields = new TreeMap<String, Field>();
			/* load all fields in this class */
			for (Field field : MadeOptions.class.getDeclaredFields())
			{
				allFields.put(field.getName(), field);
			}

			for (String line : fileContent)
			{
				if (line.startsWith("#"))
					continue;
				String[] splits = line.split("=");
				if (allFields.containsKey(splits[0]))
				{
					/**
					 * Parse the text file and load all values in the respective field.
					 * In theory we could simply make a map<string=fieldname,string=fieldvalue> and let the user specify how to parse the fieldvalue on read (ex. myVal = (Boolean)RTOptions.get(fieldname)) .
					 * However when doing so we would not have a default value available in RTOptions if the value is not in the options file.
					 * So the default value is specified in the RTOptions class, and if we know the type we can parse the type directly here.  
					 */
					try
					{
						logger.info("Setting option '%s' to value '%s'", splits[0], splits[1]);
						Object newVal;

						if (allFields.get(splits[0]).getType().equals(String.class))
						{
							newVal = splits[1];
						}
						else if (allFields.get(splits[0]).getType().equals(Integer.class))
						{
							newVal = Integer.parseInt(splits[1]);
						}
						else if (allFields.get(splits[0]).getType().equals(Boolean.class))
						{
							newVal = Boolean.parseBoolean(splits[1]);
						}
						else
						{
							throw new MadeException("Option type not yet supported: %s (%s)", allFields.get(splits[0]).getType().getName(), line);
						}

						allFields.get(splits[0]).set(null, newVal);

					}
					catch (Exception e)
					{
						logger.exception(e);
					}
				}
				else
				{
					logger.warning("Field '%s' set in options file does not exist in RteTester (%s)", splits[0], line);
				}
			}
		}

	}

}
