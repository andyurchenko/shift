package org;

import org.application.Application;
import org.application.ApplicationException;

public class Main {
    public static void main(String[] args) {
        try {
            final Application application = new Application(args);
            application.run();
        } catch (ApplicationException e) {
            System.out.println(e.getErrorMessage());
        }

    }
}