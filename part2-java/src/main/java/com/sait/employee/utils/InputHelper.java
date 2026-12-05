package com.sait.employee.utils;

import com.sait.employee.utils.exception.InputEndedException;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Reads and checks the input from the keyboard.
 * Each read method asks again until the input is valid.
 * At the end of the input (EOF) it throws InputEndedException.
 */
public class InputHelper {


    private final Scanner scanner = new Scanner(System.in);

    /** Reads text that is not empty. */
    public String readNonEmpty(String prompt) throws InputEndedException {
        while (true) {
            System.out.print(prompt + ": ");
            checkEOF();
            String input = scanner.nextLine();
            if (input.trim().isEmpty()) {
                printError("value cannot be empty.");
                continue;
            }
            return input.trim();
        }
    }

    /** Reads a name: not empty, at most 30 characters, no comma (a comma would break the CSV file). */
    public String readName(String prompt) throws InputEndedException {
        while (true) {
            String name = readNonEmpty(prompt);
            if (name.length() > 30) {
                printError("name must be at most 30 characters.");
                continue;
            }
            if (name.contains(",")) {
                printError("name cannot contain a comma.");
                continue;
            }
            return name;
        }
    }

    /** Reads a whole number between min and max. */
    public int readInt(String prompt, int min, int max) throws InputEndedException {
        return readInt(prompt, min, max, "please enter a whole number between " + min + " and " + max + ".");
    }

    /** Same as above, but with our own error message. */
    public int readInt(String prompt, int min, int max, String errorMessage) throws InputEndedException {
        while (true) {
            System.out.print(prompt + ": ");
            checkEOF();
            String input = scanner.nextLine();
            if (input.trim().isEmpty()) {
                printError("value cannot be empty.");
                continue;
            }
            // Check the format first, so Java and C# accept exactly the same text.
            if (!input.trim().matches("[+-]?[0-9]+")) {
                printError(errorMessage);
                continue;
            }
            try {
                // Convert the text to an int (explicit conversion).
                int value = Integer.parseInt(input.trim());
                if (min <= value && value <= max) {
                    return value;
                } else {
                    printError(errorMessage);
                }
            } catch (NumberFormatException e) {
                // The number is too big for an int.
                printError(errorMessage);
            }
        }
    }

    /** Reads a date of birth in the format yyyy-MM-dd. */
    public LocalDate readDate(String prompt) throws InputEndedException {
        while (true) {
            System.out.print(prompt + ": ");
            checkEOF();
            String input = scanner.nextLine();
            if (input.trim().isEmpty()) {
                printError("value cannot be empty.");
                continue;
            }
            try {
                // parse() throws DateTimeParseException when the text is not a valid date.
                LocalDate date = LocalDate.parse(input.trim());
                if (date.isAfter(LocalDate.now())) {
                    printError("date of birth cannot be in the future.");
                    continue;
                }
                int age = Period.between(date, LocalDate.now()).getYears();
                if (age < 16 || age > 80) {
                    printError("age must be between 16 and 80.");
                    continue;
                }
                return date;
            } catch (DateTimeParseException e) {
                printError("invalid date, use yyyy-MM-dd.");
            }

        }
    }

    /** Reads a number with decimals between min and max. */
    public double readDouble(String prompt, double min, double max, String errorMessage) throws InputEndedException {
        while (true) {
            System.out.print(prompt + ": ");
            checkEOF();
            String input = scanner.nextLine();
            if (input.trim().isEmpty()) {
                printError("value cannot be empty.");
                continue;
            }
            // Check the format first (digits, with an optional decimal part).
            if (!input.trim().matches("[0-9]+(\\.[0-9]+)?")) {
                printError(errorMessage);
                continue;
            }
            // Convert the text to a double (explicit conversion).
            double value = Double.parseDouble(input.trim());
            if (min <= value && value <= max) {
                return value;
            }
            printError(errorMessage);
        }
    }

    /** Reads F, P or M (upper or lower case). */
    public char readEmployeeType(String prompt) throws InputEndedException {
        while (true) {
            System.out.print(prompt + ": ");
            checkEOF();
            String input = scanner.nextLine();
            if (input.trim().isEmpty()) {
                printError("value cannot be empty.");
                continue;
            }
            String employeeType = input.trim().toUpperCase();
            if (!employeeType.equals("F") && !employeeType.equals("P") && !employeeType.equals("M")) {
                printError("Employee type must be F, P or M.");
                continue;
            }
            // The text has one character here, so charAt(0) is safe.
            return employeeType.charAt(0);
        }
    }


    private void printError(String errorMessage) {
        System.out.println("[ERROR]: " + errorMessage);
    }

    // Stops the program flow when there is no more input.
    private void checkEOF() throws InputEndedException {
        if (!scanner.hasNextLine()) {
            throw new InputEndedException();
        }
    }
}
