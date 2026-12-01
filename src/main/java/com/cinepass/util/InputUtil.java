package com.cinepass.util;

import java.util.Scanner;

/**
 * Shared console input validation helpers.
 * Every method loops until valid input is entered, so invalid entries
 * re-prompt instead of crashing the program.
 */
public final class InputUtil {

    private InputUtil() {
    }

    /** Reads an integer. Re-prompts on non-numeric input. */
    public static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input.");
            }
        }
    }

    /** Reads an integer that must be 0 or greater. */
    public static int readNonNegativeInt(Scanner scanner, String prompt) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Invalid input.");
        }
    }

    /** Reads a decimal number that must be 0 or greater. */
    public static double readNonNegativeDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (value >= 0) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // fall through to the error message below
            }
            System.out.println("Invalid input.");
        }
    }

    /** Reads non-empty text. Entering 0 returns null (means "Back"). */
    public static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                return null;
            }
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Invalid input.");
        }
    }

    /** Reads Y or N (case-insensitive). */
    public static boolean readYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("Y")) {
                return true;
            }
            if (input.equals("N")) {
                return false;
            }
            System.out.println("Invalid input.");
        }
    }

    /**
     * Reads one of the allowed values (case-insensitive, returned in upper case).
     * Entering 0 returns null (means "Back").
     */
    public static String readChoice(Scanner scanner, String prompt, String invalidMessage, String... allowed) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("0")) {
                return null;
            }
            for (String option : allowed) {
                if (input.equals(option)) {
                    return input;
                }
            }
            System.out.println(invalidMessage);
        }
    }
}
