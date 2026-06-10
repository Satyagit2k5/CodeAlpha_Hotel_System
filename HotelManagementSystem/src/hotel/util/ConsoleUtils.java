package hotel.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Static utility methods for console I/O.
 */
public final class ConsoleUtils {

    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String CYAN   = "\u001B[36m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String RED    = "\u001B[31m";
    public static final String BLUE   = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";

    private ConsoleUtils() {}

    public static void printHeader(String title) {
        String border = "═".repeat(60);
        System.out.println(CYAN + BOLD);
        System.out.println("╔" + border + "╗");
        System.out.printf("║  %-58s║%n", title);
        System.out.println("╚" + border + "╝");
        System.out.print(RESET);
    }

    public static void printSectionHeader(String title) {
        System.out.println(BLUE + BOLD + "\n── " + title + " " + "─".repeat(40 - title.length()) + RESET);
    }

    public static void printSuccess(String msg) { System.out.println(GREEN + "  ✔ " + msg + RESET); }
    public static void printError(String msg)   { System.out.println(RED   + "  ✘ " + msg + RESET); }
    public static void printInfo(String msg)    { System.out.println(YELLOW+ "  ℹ " + msg + RESET); }
    public static void printWarning(String msg) { System.out.println(YELLOW+ "  ⚠ " + msg + RESET); }

    public static void printMenuOption(int num, String label) {
        System.out.printf("  %s[%d]%s %s%n", CYAN, num, RESET, label);
    }

    public static void divider() {
        System.out.println(BLUE + "  " + "─".repeat(56) + RESET);
    }

    public static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print("  " + prompt + " [" + min + "-" + max + "]: ");
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v >= min && v <= max) return v;
                printError("Enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                printError("Invalid input. Please enter a number.");
            }
        }
    }

    public static String readNonEmpty(Scanner sc, String prompt) {
        while (true) {
            System.out.print("  " + prompt + ": ");
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            printError("This field cannot be empty.");
        }
    }

    public static String readOptional(Scanner sc, String prompt) {
        System.out.print("  " + prompt + " (press Enter to skip): ");
        return sc.nextLine().trim();
    }

    public static LocalDate readDate(Scanner sc, String prompt) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        while (true) {
            System.out.print("  " + prompt + " (dd-MM-yyyy): ");
            try {
                LocalDate d = LocalDate.parse(sc.nextLine().trim(), fmt);
                return d;
            } catch (DateTimeParseException e) {
                printError("Invalid date. Use format dd-MM-yyyy.");
            }
        }
    }

    public static boolean confirm(Scanner sc, String prompt) {
        System.out.print("  " + prompt + " [y/N]: ");
        return sc.nextLine().trim().equalsIgnoreCase("y");
    }

    public static void pause(Scanner sc) {
        System.out.print("\n  Press Enter to continue...");
        sc.nextLine();
    }
}
