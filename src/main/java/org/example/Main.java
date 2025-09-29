package org.example;

import org.apache.commons.cli.*;
import org.slf4j.Logger;

import java.time.format.DateTimeParseException;

import static java.time.LocalDate.parse;
import static org.apache.commons.cli.Option.builder;
import static org.slf4j.LoggerFactory.getLogger;

public class Main {
    private static final Logger LOG = getLogger(Main.class);
    private static final String MISSING_FILE_ERROR = "Missing required option: f";
    private static final String MISSING_FILE_ERROR_MESSAGE = "No file option provided. Please provide a cookie log file using -f or --file.";
    private static final String MISSING_DATE_ERROR = "No date option provided.";
    private static final String MISSING_DATE_ERROR_MESSAGE = "No date option provided. Please provide a date in YYYY-MM-DD format using -d or --date.";
    private static final String INVALID_DATE_ERROR_MESSAGE = "Invalid date format: {}";
    public static void main(String[] args) {
        try {
            printMostActiveCookies(parseArgs(args));
        } catch (ParseException e) {
            if (e.getMessage().contains(MISSING_FILE_ERROR)) {
                LOG.error(MISSING_FILE_ERROR_MESSAGE);
            }
            if (e.getMessage().contains(MISSING_DATE_ERROR)) {
                LOG.error(MISSING_DATE_ERROR_MESSAGE);
            }
            new HelpFormatter().printHelp("Main", buildOptions());
        }
    }

    private static Options buildOptions() {
        return new Options()
            .addOption(builder("f").longOpt("file").hasArg()
                .desc("Cookie log CSV file to process").required().build())
            .addOption(builder("d").longOpt("date").hasArg()
                .desc("Date in YYYY-MM-DD format").required().build());
    }

    private static CommandLine parseArgs(String[] args) throws ParseException {
        return new DefaultParser().parse(buildOptions(), args);
    }

    private static void printMostActiveCookies(CommandLine cmdLine) {
        final var targetDate = cmdLine.getOptionValue("d");

        try {
            parse(targetDate);
        } catch (DateTimeParseException e) {
            LOG.error(INVALID_DATE_ERROR_MESSAGE, targetDate);
            return;
        }

        new CookieLogProcessor(cmdLine.getOptionValue("f"))
            .getMostActiveCookies(targetDate)
            .forEach(LOG::info);
    }

}
