package org.application;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Application {
    private final Configuration configuration;
    private Statistics statistics = null;

    private Path pathToIntegersFile;
    private Path pathToFloatsFile;
    private Path pathToStringsFile;

    private boolean isIntegersFilePresent;
    private boolean isFloatsFilePresent;
    private boolean isStringsFilePresent;

    private final String INTEGER_REGEXP = "^[+-]?\\d+$";
    private final String FLOAT_REGEXP = "^[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?[fFdD]?$";
    // Примеры: 1.23E-10, 1.23e4, 45.67F, 789d, 0.123D, 123.456, etc

    public Application(final String[] args) {
        configuration = new Configuration(args);
        createPathsToOutputFiles();
        if (configuration.isShortStatistics() || configuration.isFullStatistic()) {
            statistics = new Statistics();
        }
    }

    public void run() {
        try {
            if (!configuration.isAppendToFile()) {
                deleteOutputFileIfExists(pathToIntegersFile);
                deleteOutputFileIfExists(pathToFloatsFile);
                deleteOutputFileIfExists(pathToStringsFile);
            }

            final Pattern integerPattern = Pattern.compile(INTEGER_REGEXP);
            final Pattern floatPattern = Pattern.compile(FLOAT_REGEXP);
            Matcher matcher;
            for (Path filePath : configuration.getFilePaths()) {
                try (BufferedReader reader = Files.newBufferedReader(filePath)) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        // Если число целое.
                        matcher = integerPattern.matcher(line);
                        if (matcher.matches()) {
                            if (!isIntegersFilePresent) {
                                createOutputFileIfNeeds(pathToIntegersFile);
                                isIntegersFilePresent = true;
                            }
                            writeToFile(line, pathToIntegersFile);
                            calculateStatisticsIfNecessary(line, StatisticsType.INTEGERS);
                            continue;
                        }
                        // Если число с дробной частью.
                        matcher = floatPattern.matcher(line);
                        if (matcher.matches()) {
                            if (!isFloatsFilePresent) {
                                createOutputFileIfNeeds(pathToFloatsFile);
                                isFloatsFilePresent = true;
                            }
                            writeToFile(line, pathToFloatsFile);
                            calculateStatisticsIfNecessary(line, StatisticsType.FLOATS);
                            continue;
                        }
                        // Всё, что не попало в числа, считаем строками.
                        if (!isStringsFilePresent) {
                            createOutputFileIfNeeds(pathToStringsFile);
                            isStringsFilePresent = true;
                        }
                        writeToFile(line, pathToStringsFile);
                        calculateStatisticsIfNecessary(line, StatisticsType.STRINGS);
                    }
                } catch (IOException e) {
                    throw new ApplicationException("Error occurred while reading from the file: " + e.getMessage());
                }
            }

            if (configuration.isShortStatistics()) {
                printOutShortStatistics();
            }
            if (configuration.isFullStatistic()) {
                printOutLongStatistics();
            }
        } catch (ApplicationException e) {
            System.out.println(e.getErrorMessage());
        }
    }

    private void writeToFile(final String str, final Path pathToFile) {
        try {
            Files.writeString(
                    pathToFile,
                    str + "\n",
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            throw new ApplicationException("Error occurred while writing to the file: " + e.getMessage());
        }
    }

    private void createOutputFileIfNeeds(final Path path) {
        try {
            // Создаем родительские директории(если нужно) и сам файл.
            if (!Files.exists(path)) {
                Path parentDir = path.getParent();
                if (parentDir != null) {
                    Files.createDirectories(parentDir);
                }
                Files.createFile(path);
            }
        } catch (IOException e) {
            throw new ApplicationException("Error occurred while trying to create an output file: '" + e.getMessage() + "'. Wrong path? ");
        }
    }

    private void deleteOutputFileIfExists(final Path path) {
        try {
            if (Files.exists(path)) {
                Files.deleteIfExists(path);
            }
        } catch (IOException e) {
            throw new ApplicationException("Error occurred while trying to delete file — " + path + ". Wrong path or no such file?");
        }
    }

    private String composeFullFileName(final String fileName) {
        String resultFileName = fileName;
        final String resultFilePrefix = configuration.getResultFilePrefix();
        if (resultFilePrefix != null && !resultFilePrefix.isBlank()) {
            resultFileName = resultFilePrefix + fileName;
        }

        final String outputPath = configuration.getOutputPath();
        if (outputPath != null && !outputPath.isBlank()) {
            resultFileName = outputPath + resultFileName;
        }

        return resultFileName;
    }

    private void printOutShortStatistics() {
        System.out.println("Number of elements added in the integers file is " + statistics.getIntegersElementCounter());
        System.out.println("Number of elements added in the floats file is " + statistics.getFloatsElementCounter());
        System.out.println("Number of elements added in the strings file is " + statistics.getStringsElementCounter());
    }

    private void printOutLongStatistics() {
        System.out.println("Number of elements added in the integers file is " + statistics.getIntegersElementCounter());
        if (statistics.getIntegersElementCounter() > 0) {
            System.out.println("MIN integer value is " + statistics.getMinIntAmount());
            System.out.println("MAX integer value is " + statistics.getMaxIntAmount());
            System.out.println("Total sum integer value is " + statistics.getSumInt());
            System.out.println("Avg integer value is " + (double) statistics.getSumInt() / statistics.getIntegersElementCounter());
        }

        System.out.println("Number of elements added in the floats file is " + statistics.getFloatsElementCounter());
        if (statistics.getFloatsElementCounter() > 0) {
            System.out.println("MIN float value is " + statistics.getMinFloatAmount());
            System.out.println("MAX float value is " + statistics.getMaxFloatAmount());
            System.out.println("Total sum float value is " + statistics.getSumFloat());
            System.out.println("Avg float value is " + statistics.getSumFloat() / statistics.getFloatsElementCounter());
        }

        System.out.println("Number of elements added in the strings file is " + statistics.getStringsElementCounter());
        if (statistics.getStringsElementCounter() > 0) {
            System.out.println("Shortest string length is " + statistics.getShortestStringLength());
            System.out.println("Longest string length is " + statistics.getLongestStringLength());
        }
    }

    private void calculateStatisticsIfNecessary(final String line, final StatisticsType type) {
        if (type == StatisticsType.INTEGERS) {
            if (configuration.isShortStatistics()) {
                statistics.incrementIntegersElementCounter();
            }
            if (configuration.isFullStatistic()) {
                long value;
                try {
                    value = Long.parseLong(line);
                } catch (NumberFormatException e) {
                    System.out.println("Wrong number format: " + line);
                    return;
                }

                if (value < statistics.getMinIntAmount()) {
                    statistics.setMinIntAmount(value);
                }
                if (value > statistics.getMaxIntAmount()) {
                    statistics.setMaxIntAmount(value);
                }
                statistics.addToSumInt(value);
                statistics.incrementIntegersElementCounter();
            }
        }

        if (type == StatisticsType.FLOATS) {
            if (configuration.isShortStatistics()) {
                statistics.incrementFloatsElementCounter();
            }
            if (configuration.isFullStatistic()) {
                double value;
                try {
                    value = Double.parseDouble(line);
                } catch (NumberFormatException e) {
                    System.out.println("Wrong number format: " + line);
                    return;
                }

                if (value < statistics.getMinIntAmount()) {
                    statistics.setMinFloatAmount(value);
                }
                if (value > statistics.getMaxIntAmount()) {
                    statistics.setMaxFloatAmount(value);
                }
                statistics.addToSumFloat(value);
                statistics.incrementFloatsElementCounter();
            }
        }

        if (type == StatisticsType.STRINGS) {
            if (configuration.isShortStatistics()) {
                statistics.incrementStringsElementCounter();
            }
            if (configuration.isFullStatistic()) {
                statistics.incrementStringsElementCounter();
                if (line.length() < statistics.getShortestStringLength()) {
                    statistics.setShortestStringLength(line.length());
                }
                if (line.length() > statistics.getLongestStringLength()) {
                    statistics.setLongestStringLength(line.length());
                }
            }
        }
    }

    private void createPathsToOutputFiles() {
        try {
            pathToIntegersFile = Path.of(
                    composeFullFileName(configuration.getBaseIntegersFileName())
            );
            pathToFloatsFile = Path.of(
                    composeFullFileName(configuration.getBaseFloatsFileName())
            );
            pathToStringsFile = Path.of(
                    composeFullFileName(configuration.getBaseStringsFileName())
            );
        } catch (InvalidPathException e) {
            throw new ApplicationException("Looks like there is some problem with the given path: " + e.getMessage());
        }

    }
}
