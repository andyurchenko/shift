package org.application;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Configuration {
    private final String OUTPUT_PATH_KEY = "-o";
    private final String PREFIX_FOR_RESULT_FILES_KEY = "-p";
    private final String APPEND_TO_FILE_KEY = "-a";
    private final String SHORT_STATISTICS_TYPE_KEY = "-s";
    private final String FULL_STATISTICS_TYPE_KEY = "-f";

    private final String keyPatternRegExp = "^-[a-z]$";

    private final String baseIntegersFileName = "integers.txt";
    private final String baseFloatsFileName = "floats.txt";
    private final String baseStringsFileName = "strings.txt";

    private final List<Path> filePaths = new ArrayList<>();
    private String outputPath;
    private String resultFilePrefix;
    private boolean appendToFile = false;
    private boolean shortStatistic = false;
    private boolean fullStatistic = false;


    public Configuration(final String[] args) {
        final Pattern keyPattern = Pattern.compile(keyPatternRegExp);
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case OUTPUT_PATH_KEY -> {
                    if (i == args.length - 1) {
                        throw new ApplicationException("There is no output path for the option: " + args[i]);
                    }

                    final Matcher matcher = keyPattern.matcher(args[i + 1]);
                    // Если после ключа, который требует параметра, идет сразу следующий ключ, то ошибка.
                    if (matcher.matches()) {
                        throw new ApplicationException("There is no output path for the option: " + args[i]);
                    }
                    outputPath = args[i + 1];
                }

                case PREFIX_FOR_RESULT_FILES_KEY -> {
                    if (i == args.length - 1) {
                        throw new ApplicationException("There is no prefix for result files for option: " + args[i]);
                    }

                    final Matcher matcher = keyPattern.matcher(args[i + 1]);
                    // Если после ключа, который требует параметра, идет сразу следующий ключ, то ошибка.
                    if (matcher.matches()) {
                        throw new ApplicationException("There is no prefix for result files for option: " + args[i]);
                    }
                    resultFilePrefix = args[i + 1];
                }

                case APPEND_TO_FILE_KEY -> appendToFile = true;
                case SHORT_STATISTICS_TYPE_KEY -> shortStatistic = true;
                case FULL_STATISTICS_TYPE_KEY -> fullStatistic = true;

                default -> {
                    // Похожа ли строка на ключ?
                    Matcher matcher = keyPattern.matcher(args[i]);
                    if (matcher.matches()) {
                        throw new ApplicationException("Unknown key: " + args[i]);
                    }
                    // Всё, что не выглядит как ключ, считаем именами файлов.
                    // Если возможное имя файла идет первым среди всех аргументов, то сохраняем его.
                    if (i == 0) {
                        filePaths.add(Paths.get(args[i]));
                    } else {
                        // Если далее встретили возможное имя файла, то смотрим предыдущий аргумент
                        // если это любой ключ, кроме -a, -f, -s, то считаем данную строку аргументом ключа, а не именем файла.
                        matcher = keyPattern.matcher(args[i - 1]);
                        if (
                                !matcher.matches()
                                || args[i - 1].equals(APPEND_TO_FILE_KEY)
                                || args[i - 1].equals(SHORT_STATISTICS_TYPE_KEY)
                                || args[i - 1].equals(FULL_STATISTICS_TYPE_KEY)
                        ) {
                            filePaths.add(Paths.get(args[i]));
                        }
                    }
                }
            }
        }

        checkFileAvailability();
        if (shortStatistic && fullStatistic) {
            throw new ApplicationException("You should choose only one statistics type from two.");
        }
    }

    private void checkFileAvailability() {
        for (Path filePath : filePaths) {
            if (!Files.exists(filePath)) {
                throw new ApplicationException("Error: there is no such file: " + filePath);
            }

            if (!Files.isRegularFile(filePath)) {
                throw new ApplicationException("Error: it is not a regular file: " + filePath);
            }

            if (!Files.isReadable(filePath)) {
                throw new ApplicationException("Error: the file is not readable: " + filePath);
            }
        }
    }

    public String getOutputPath() {
        return outputPath;
    }

    public String getResultFilePrefix() {
        return resultFilePrefix;
    }

    public boolean isAppendToFile() {
        return appendToFile;
    }

    public boolean isShortStatistics() {
        return shortStatistic;
    }

    public boolean isFullStatistic() {
        return fullStatistic;
    }

    public List<Path> getFilePaths() {
        return filePaths;
    }

    public String getBaseIntegersFileName() {
        return baseIntegersFileName;
    }

    public String getBaseFloatsFileName() {
        return baseFloatsFileName;
    }

    public String getBaseStringsFileName() {
        return baseStringsFileName;
    }
}
