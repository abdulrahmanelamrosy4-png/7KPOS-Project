import java.util.Scanner;

public class Input {

    private final Scanner sc;

    public Input(Scanner sc) {
        this.sc = sc;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt).trim();
            if (!Validate.isWholeNumber(line)) {
                System.out.println("Please enter a whole number.");
            } else {
                int v = Validate.toInt(line);
                if (v >= min && v <= max) {
                    return v;
                }
                System.out.println("Must be between " + min + " and " + max + ".");
            }
        }
    }

    public String readText(String prompt, int min, int max) {
        while (true) {
            String s = readLine(prompt).trim();
            if (s.isEmpty()) {
                System.out.println("This cannot be empty.");
            } else if (s.length() < min || s.length() > max) {
                System.out.println("Must be " + min + "-" + max + " characters.");
            } else {
                return s;
            }
        }
    }

    public String readName(String prompt) {
        while (true) {
            String s = readLine(prompt).trim();
            if (Validate.isValidName(s)) {
                return s;
            }
            System.out.println("Name: 2-40 characters, letters only (spaces, - ' . allowed).");
        }
    }

    public String readPhone(String prompt) {
        while (true) {
            String s = readLine(prompt).trim();
            if (Validate.isValidPhone(s)) {
                return s;
            }
            System.out.println("Phone: 8-15 digits, optionally starting with +.");
        }
    }

    public String readUsername(String prompt) {
        while (true) {
            String s = readLine(prompt).trim();
            if (Validate.isValidUsername(s)) {
                return s.toLowerCase();
            }
            System.out.println("Username: 3-20 characters, start with a letter, then letters, digits or _.");
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String s = readLine(prompt + " (y/n): ").trim().toLowerCase();
            switch (s) {
                case "y", "yes" -> {
                    return true;
                }
                case "n", "no" -> {
                    return false;
                }
                default -> System.out.println("Please answer y or n.");
            }
        }
    }

    public BookingDate readDate(String title, int minDay, int maxDay) {
        while (true) {
            System.out.println(title);
            int d = readInt("  Day (1-31): ", 1, 31);
            int m = readInt("  Month (1-12): ", 1, 12);
            int y = readInt("  Year (" + BookingDate.MIN_YEAR + "-" + BookingDate.MAX_YEAR + "): ",
                            BookingDate.MIN_YEAR, BookingDate.MAX_YEAR);
            if (!BookingDate.isValid(y, m, d)) {
                System.out.println("That date does not exist. Try again.");
            } else {
                BookingDate date = new BookingDate(y, m, d);
                int n = date.toDayNumber();
                if (n < minDay || n > maxDay) {
                    System.out.println("The date must be between "
                        + BookingDate.fromDayNumber(minDay) + " and "
                        + BookingDate.fromDayNumber(maxDay) + ".");
                } else {
                    return date;
                }
            }
        }
    }
}
