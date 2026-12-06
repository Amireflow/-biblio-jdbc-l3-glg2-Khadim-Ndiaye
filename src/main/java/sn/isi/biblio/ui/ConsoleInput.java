package sn.isi.biblio.ui;

import java.util.Scanner;

public class ConsoleInput {

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public String readRequiredString(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Ce champ est obligatoire.");
        }
    }

    public String readOptionalString(String prompt) {
        String value = readLine(prompt);
        if (value.isEmpty()) {
            return null;
        }
        return value;
    }

    public String readStringOrKeep(String prompt, String currentValue) {
        String value = readLine(prompt + " (actuel : " + (currentValue != null ? currentValue : "-") + ") : ");
        if (value.isEmpty()) {
            return currentValue;
        }
        return value;
    }

    public int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre entier valide.");
            }
        }
    }

    public int readIntOrKeep(String prompt, int currentValue) {
        while (true) {
            String value = readLine(prompt + " (actuel : " + currentValue + ") : ");
            if (value.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre entier valide.");
            }
        }
    }
}
