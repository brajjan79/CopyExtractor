package com.github.extractor.configuration;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.help.HelpFormatter;

import com.github.extractor.App;
import com.github.extractor.exceptions.ArgsExitGivenException;
import com.github.extractor.exceptions.InputException;
import com.github.extractor.extraction.ArchiveExtractorReporter;
import com.google.gson.JsonObject;

public class Cli {

    protected static final boolean VALUE_REQUIRED = true;
    protected static final boolean VALUE_NOT_REQUIRED = false;

    private static final String JAR_FILE_NAME = "CopyExtractor-<version>.jar";

    /**
     *
     *
     * @param args - Program input args
     * @throws ArgsExitGivenException
     */
    public static JsonObject parseArgs(final String[] args) throws ArgsExitGivenException {
        final Options options = addOptions(isConfigFileRequired(args));
        final CommandLine commandLine = parseInputToCommandLine(args, options);
        final JsonObject inputConfig = parseCommandLineInputToJson(commandLine);
        return inputConfig;
    }

    private static boolean isConfigFileRequired(final String[] args) {
        for (final String argument : args) {
            if (argument.equals("--" + CliKeys.CONFIG_FILE_PATH.name)
                    || argument.equals("-" + CliKeys.CONFIG_FILE_PATH.shortName)) {
                return true;
            }
        }
        return false;
    }

    private static JsonObject parseCommandLineInputToJson(final CommandLine commandLine) {
        final JsonObject inputConfig = new JsonObject();

        for (final Option option : commandLine.getOptions()) {
            final String key = option.getLongOpt();
            final String value = option.getValue();
            inputConfig.addProperty(key, value);
        }
        return inputConfig;
    }

    private static Options addOptions(final boolean isConfigFileRequired) {
        final Options options = new Options();
        for (final CliKeys key : CliKeys.values()) {
            final Option option = new Option(key.shortName, key.name, key.hasArgs, key.description);
            option.setRequired(key.isRequired(isConfigFileRequired));
            option.setArgName(key.argumentName);
            options.addOption(option);
        }

        return options;
    }

    private static CommandLine parseInputToCommandLine(final String[] args, final Options options) throws ArgsExitGivenException {
        checkForHelpOption(args, options);
        try {
            final CommandLineParser parser = new DefaultParser();
            final CommandLine commandLine = parser.parse(options, args);
            return commandLine;
        } catch (final ParseException e) {
            System.out.println(e.getMessage());
            printHelp(options);
            throw new InputException("Missing required options!");
        }
    }

    private static void checkForHelpOption(final String[] args, final Options options) throws ArgsExitGivenException {
        for (final String argument : args) {
            final Boolean containsHelp = argument.equals("--help") || argument.equals("-h");
            if (containsHelp) {
                printHelp(options);
                throw new ArgsExitGivenException("Help option was given.");
            }
            final Boolean containsVersion = argument.equals("--version") || argument.equals("-v");
            if (containsVersion) {
                printVersion();
                throw new ArgsExitGivenException("Version option was given.");
            }
            final Boolean containsListExtractors = argument.equals("--list-extractors") || argument.equals("-le");
            if (containsListExtractors) {
                new ArchiveExtractorReporter().printAvailableExtractors();
                throw new ArgsExitGivenException("List extractors option was given.");
            }
        }
    }

    private static void printHelp(final Options options) {
        final HelpFormatter formatter = HelpFormatter.builder()
                .setComparator((first, second) -> 0)
                .setShowSince(false)
                .get();
        final String usageExample = String.format("java -jar %s [options]", JAR_FILE_NAME);
        final String footer = "Use --config-file-path <path> OR --source-folder <path> --target-folder <path>.\n"
                + "Flags such as --recursive take no value; omit them for false.\n"
                + "With a configuration file, only --dry-run and --archive-extractor override its settings.\n"
                + "JSON keys use camelCase: fileTypes, ignore, includeFolders, groupByRegex, keepFolder, "
                + "createFolder, keepFolderStructure, recursive, dryRun, archiveExtractor.\n"
                + "JSON folder pairs: folders: [{\"inputFolder\": \"...\", \"outputFolder\": \"...\"}].";
        try {
            formatter.printHelp(usageExample, "\nOptions:\n", options, footer, false);
        } catch (final IOException e) {
            throw new InputException("Unable to print help text.");
        }
    }

    private static void printVersion() {
        final Properties prop = new Properties();
        try (InputStream input = App.class.getClassLoader().getResourceAsStream("version.properties")) {
            prop.load(input);
            final String version = prop.getProperty("version");
            System.out.println(version);
        } catch (final IOException ex) {
            System.out.println("Sorry, unable to find version.properties");
        }
    }

}
