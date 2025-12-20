package org.application;

import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ConfigurationTest {
    @Test
    public void configurationTwoTypeOfStatistics() {
        final String[] args = getArgsArray("-s", "-f");
        ApplicationException ex = assertThrows(ApplicationException.class, () -> new Configuration(args));
        assertEquals("You should choose only one statistics type from two.", ex.getErrorMessage());
    }

    @Test
    public void configurationNoOutputPathWithO() {
        String[] args = getArgsArray("-o", "-f");
        String[] finalArgs1 = args;
        ApplicationException ex = assertThrows(ApplicationException.class, () -> new Configuration(finalArgs1));
        assertEquals("There is no output path for the option: -o", ex.getErrorMessage());

        args = getArgsArray("-f", "-o");
        String[] finalArgs2 = args;
        ex = assertThrows(ApplicationException.class, () -> new Configuration(finalArgs2));
        assertEquals("There is no output path for the option: -o", ex.getErrorMessage());
    }

    @Test
    public void configurationNoPrefixForFileWithP() {
        String[] args = getArgsArray("-p", "-f");
        ApplicationException ex = assertThrows(ApplicationException.class, () -> new Configuration(args));
        assertEquals("There is no prefix for result files for option: -p", ex.getErrorMessage());
    }

    @Test
    public void configurationUnknownKey() {
        String[] args = getArgsArray("-x", "-f");
        String[] finalArgs = args;
        ApplicationException ex = assertThrows(ApplicationException.class, () -> new Configuration(finalArgs));
        assertEquals("Unknown key: -x", ex.getErrorMessage());

        args = getArgsArray("-f", "-x");
        String[] finalArgs1 = args;
        ex = assertThrows(ApplicationException.class, () -> new Configuration(finalArgs1));
        assertEquals("Unknown key: -x", ex.getErrorMessage());
    }

    @Test
    public void configurationNoInputFile() {
        String[] args = getArgsArray("-f", "in4.txt");
        ApplicationException ex = assertThrows(ApplicationException.class, () -> new Configuration(args));
        assertEquals("Error: there is no such file: in4.txt", ex.getErrorMessage());
    }


    private String[] getArgsArray(final String... args) {
        final String[] resultArgs = new String[args.length];
        int i = 0;
        for (String s : args) {
            resultArgs[i++] = s;
        }

        return resultArgs;
    }
}