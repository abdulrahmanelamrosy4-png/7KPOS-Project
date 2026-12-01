import java.util.Scanner;

public class Main {

    static final int MAX_ATTEMPTS_PER_SCREEN = 5;   
    static final String[] MENU = {
        "",
        "View day schedule",
        "New booking",
        "List bookings for a day",
        "Search bookings by customer name",
        "Record a payment",
        "Cancel a booking",
        "Court statistics",
        "Revenue summary",
        "Venue settings (prices and deposit)",
        "Manage users",
        "View audit log",
        "Change my password"
    };

    static Input in;
    static Venue venue;
    static UserStore users;
    static AuditLog log;
    static BookingDate today;

    public static void main(String[] args) {
        in = new Input(new Scanner(System.in));
        venue = new Venue("7K Club");
        users = new UserStore();
        log = new AuditLog();

        System.out.println("==============================================");
        System.out.println("   YALLA OWNER POS  -  " + venue.getName());
        System.out.println("==============================================");

        int firstDay = new BookingDate(BookingDate.MIN_YEAR, 1, 1).toDayNumber();
        int lastDay = new BookingDate(BookingDate.MAX_YEAR, 12, 31).toDayNumber();
        today = in.readDate("Enter today's date:", firstDay, lastDay);

        firstRunSetup();

        if (in.readYesNo("Load 3 sample bookings for today")) {
            loadSampleData();
        }

        boolean running = true;
        while (running) {
            User u = loginScreen();
            if (u == null) {
                running = false;
            } else {
                runSession(u);
            }
        }
        System.out.println("Goodbye.");
    }

    static void firstRunSetup() {
        System.out.println();
        System.out.println("First-time setup: create the OWNER account.");
        String username = in.readUsername("Owner username: ");
        String password = readNewPassword(username, false);
        users.add(new User(username, Security.ROLE_OWNER, password, false));
        audit("system", "Owner account created: " + username);
        System.out.println("Owner account created.");
    }

    static void loadSampleData() {
        venue.addBooking(new Booking(0, "Ahmed Hassan", "+201001234567", today, 10, 1, 250, 50, "APP/PHONE"));
        venue.addBooking(new Booking(1, "Mohamed Ali", "+201112233445", today, 12, 1, 300, 300, "WALK-IN"));
        venue.addBooking(new Booking(2, "Sara Khaled", "+201098765432", today, 14, 1, 300, 60, "APP/PHONE"));
        audit("system", "Sample bookings loaded");
        System.out.println("3 sample bookings loaded.");
    }

    static void audit(String actor, String event) {
        log.add(today + " | " + Format.pad(actor, 12) + " | " + event);
    }

    static boolean canLock(User u) {
        if (!u.getRole().equals(Security.ROLE_OWNER)) {
            return true;
        }
        return users.countActiveOwnersExcept(u) > 0;
    }

    static User loginScreen() {
        int attempts = 0;
        while (attempts < MAX_ATTEMPTS_PER_SCREEN) {
            System.out.println();
            System.out.println("=== " + venue.getName() + " POS - LOGIN ===");
            String name = in.readLine("Username (0 to exit): ").trim().toLowerCase();
            if (name.equals("0")) {
                return null;
            }
            String password = in.readLine("Password: ");

            User u = users.find(name);
            boolean success = false;
            if (u != null && !u.isLocked()) {
                if (u.checkPassword(password)) {
                    success = true;
                    u.resetFailures();
                } else {
                    boolean nowLocked = u.registerFailure(canLock(u));
                    audit(u.getUsername(), "LOGIN FAILED (attempt " + u.getFailedAttempts() + ")");
                    if (nowLocked) {
                        audit(u.getUsername(), "ACCOUNT LOCKED after " + User.MAX_FAILED + " failed logins");
                    }
                }
            } else if (u != null) {
                audit(u.getUsername(), "LOGIN REFUSED (account is locked)");
            } else {
                audit("-", "LOGIN FAILED (unknown username)");
            }

            if (success && u != null) {
                audit(u.getUsername(), "LOGIN OK");
                System.out.println("Welcome, " + u.getUsername() + " (" + u.getRole() + ").");
                return u;
            }
            attempts++;
            System.out.println("Invalid username or password, or the account is locked.");
            System.out.println("If you need help, ask the owner.");
        }
        audit("-", "Login screen closed after too many failed attempts");
        System.out.println("Too many failed attempts. The program will close for safety.");
        return null;
    }

    static void runSession(User u) {
        boolean loggedIn = true;
        int denied = 0;

        while (loggedIn && u.mustChangePassword()) {
            System.out.println();
            System.out.println("You must choose a new password before you can use the system.");
            if (!changePassword(u)) {
                loggedIn = false;
            }
        }

        while (loggedIn) {
            showMenu(u);
            int choice = in.readInt("Choose an option: ", 0, 12);

            if (choice != 0 && !Security.isAllowed(u.getRole(), choice)) {
                System.out.println("Access denied: your account is not allowed to do that.");
                audit(u.getUsername(), "ACCESS DENIED for menu option " + choice);
                denied++;
                if (denied >= 3) {
                    audit(u.getUsername(), "LOGOUT after repeated denied actions");
                    System.out.println("Too many denied actions. You have been logged out.");
                    loggedIn = false;
                }
            } else {
                switch (choice) {
                    case 0 -> {
                        audit(u.getUsername(), "LOGOUT");
                        System.out.println("Logged out.");
                        loggedIn = false;
                    }
                    case 1 -> showSchedule();
                    case 2 -> newBooking(u);
                    case 3 -> listBookings(u);
                    case 4 -> searchBookings(u);
                    case 5 -> recordPayment(u);
                    case 6 -> cancelBooking(u);
                    case 7 -> courtStatistics();
                    case 8 -> revenueSummary();
                    case 9 -> venueSettings(u);
                    case 10 -> manageUsers(u);
                    case 11 -> viewAuditLog(u);
                    case 12 -> {
                        changePassword(u);
                        if (u.isLocked()) {
                            loggedIn = false;
                        }
                    }
                    default -> System.out.println("Unknown option.");
                }
            }
        }
    }

    static void showMenu(User u) {
        System.out.println();
        System.out.println("----- MAIN MENU  [" + u.getUsername() + " / " + u.getRole() + "]  "
                           + today + " -----");
        for (int i = 1; i < MENU.length; i++) {
            if (Security.isAllowed(u.getRole(), i)) {
                System.out.println(Format.padLeft("" + i, 3) + ". " + MENU[i]);
            }
        }
        System.out.println("  0. Log out");
    }

    static void showSchedule() {
        int t = today.toDayNumber();
        BookingDate date = in.readDate("Which day do you want to see?", t - 365, t + 365);
        int[][] grid = venue.buildGrid(date);

        System.out.println();
        System.out.println("Schedule for " + date);
        String header = Format.pad("Court", 12);
        for (int h = Venue.OPEN_HOUR; h < Venue.CLOSE_HOUR; h++) {
            header = header + Format.pad2(h) + " ";
        }
        System.out.println(header);
        System.out.println(Format.line('-', header.length()));

        for (int c = 0; c < grid.length; c++) {
            String row = Format.pad(venue.getCourt(c).getName(), 12);
            int free = 0;
            for (int s = 0; s < grid[c].length; s++) {
                switch (grid[c][s]) {
                    case 0 -> {
                        row = row + " . ";
                        free++;
                    }
                    case 1 -> row = row + " $ ";
                    case 2 -> row = row + " # ";
                    default -> row = row + " ? ";
                }
            }
            System.out.println(row + "  free hours: " + free);
        }
        System.out.println("Legend:  .  free     $  booked, balance due     #  booked, paid in full");
    }

    static void newBooking(User u) {
        if (venue.isFull()) {
            System.out.println("The booking list is full. Please ask the owner for help.");
            return;
        }
        System.out.println();
        System.out.println("--- New booking ---");
        for (int i = 0; i < venue.getCourtCount(); i++) {
            System.out.println("  " + (i + 1) + ". " + venue.getCourt(i));
        }
        int c = in.readInt("Court number: ", 1, venue.getCourtCount()) - 1;
        Court court = venue.getCourt(c);

        int t = today.toDayNumber();
        BookingDate date = in.readDate("Booking date (today up to one year ahead):", t, t + 365);

        int start = in.readInt("Start hour (" + Venue.OPEN_HOUR + "-" + (Venue.CLOSE_HOUR - 1) + "): ",
                               Venue.OPEN_HOUR, Venue.CLOSE_HOUR - 1);
        int maxHours = Math.min(Venue.MAX_HOURS_PER_BOOKING, Venue.CLOSE_HOUR - start);
        int hours = in.readInt("Number of hours (1-" + maxHours + "): ", 1, maxHours);

        if (venue.hasConflict(c, date, start, hours)) {
            System.out.println("Sorry, that time overlaps an existing booking. Check the day schedule.");
            return;
        }

        String name = in.readName("Customer name: ");
        String phone = in.readPhone("Customer phone: ");
        System.out.println("  1. Walk-in    2. App / phone call");
        int sourceChoice = in.readInt("How did the customer book? ", 1, 2);
        String source;
        switch (sourceChoice) {
            case 1 -> source = "WALK-IN";
            case 2 -> source = "APP/PHONE";
            default -> source = "WALK-IN";
        }

        int total = court.getPricePerHour() * hours;
        int deposit = venue.requiredDeposit(total);
        System.out.println();
        System.out.println("Total price: " + Format.money(total) + " EGP");
        System.out.println("Minimum deposit (" + venue.getDepositPercent() + "%): "
                           + Format.money(deposit) + " EGP");
        int paid = in.readInt("Amount paid now (" + deposit + "-" + total + "): ", deposit, total);

        System.out.println();
        System.out.println(court.getName() + "  " + date + "  " + Format.hourLabel(start) + "-"
                           + Format.hourLabel(start + hours) + "  for " + name);
        System.out.println("Total " + Format.money(total) + " EGP, paid " + Format.money(paid)
                           + " EGP, balance " + Format.money(total - paid) + " EGP");
        if (!in.readYesNo("Save this booking")) {
            System.out.println("Booking was NOT saved.");
            return;
        }

        Booking b = new Booking(c, name, phone, date, start, hours, total, paid, source);
        if (venue.addBooking(b)) {
            audit(u.getUsername(), "BOOKING B" + Format.pad3(b.getId()) + " created (" + court.getName()
                                   + " " + date + " " + Format.hourLabel(start) + ")");
            System.out.println("Booking saved. Booking number: B" + Format.pad3(b.getId()));
        } else {
            System.out.println("Could not save the booking. Please ask the owner for help.");
        }
    }

    static void printBooking(Booking b, User u) {
        boolean fullPhone = u.getRole().equals(Security.ROLE_OWNER);
        String courtName = venue.getCourt(b.getCourtIndex()).getName();
        System.out.println(b.toLine(courtName, fullPhone));
    }

    static void listBookings(User u) {
        int t = today.toDayNumber();
        BookingDate date = in.readDate("Which day?", t - 365, t + 365);
        System.out.println();
        System.out.println("Bookings on " + date);
        int found = 0;
        for (int i = 0; i < venue.getBookingCount(); i++) {
            Booking b = venue.getBooking(i);
            if (b.getDate().equals(date)) {
                printBooking(b, u);
                found++;
            }
        }
        if (found == 0) {
            System.out.println("No bookings on that day.");
        } else {
            System.out.println(found + " booking(s).");
        }
    }

    static void searchBookings(User u) {
        String term = in.readText("Part of the customer name: ", 1, 40).toLowerCase();
        System.out.println();
        int found = 0;
        for (int i = 0; i < venue.getBookingCount(); i++) {
            Booking b = venue.getBooking(i);
            if (b.getCustomerName().toLowerCase().contains(term)) {
                printBooking(b, u);
                found++;
            }
        }
        if (found == 0) {
            System.out.println("No matching bookings.");
        } else {
            System.out.println(found + " booking(s) found.");
        }
    }

    static Booking askForBooking() {
        int id = in.readInt("Booking number (for B003 type 3): ", 1, 999999);
        int index = venue.findBookingIndex(id);
        if (index == -1) {
            System.out.println("No booking with that number.");
            return null;
        }
        return venue.getBooking(index);
    }

    static void recordPayment(User u) {
        Booking b = askForBooking();
        if (b == null) {
            return;
        }
        printBooking(b, u);
        if (!b.isConfirmed()) {
            System.out.println("This booking is cancelled, so no payment can be taken.");
            return;
        }
        if (b.getBalance() == 0) {
            System.out.println("This booking is already paid in full.");
            return;
        }
        System.out.println("Balance due: " + Format.money(b.getBalance()) + " EGP");
        int amount = in.readInt("Amount received (1-" + b.getBalance() + "): ", 1, b.getBalance());
        if (!in.readYesNo("Record " + Format.money(amount) + " EGP for B" + Format.pad3(b.getId()))) {
            System.out.println("Nothing was recorded.");
            return;
        }
        if (b.addPayment(amount)) {
            audit(u.getUsername(), "PAYMENT B" + Format.pad3(b.getId()) + " +" + amount + " EGP");
            System.out.println("Payment recorded. New balance: " + Format.money(b.getBalance()) + " EGP");
        } else {
            System.out.println("The payment could not be recorded.");
        }
    }

    static void cancelBooking(User u) {
        if (!Security.isAllowed(u.getRole(), 6)) {   
            System.out.println("Access denied.");
            return;
        }
        Booking b = askForBooking();
        if (b == null) {
            return;
        }
        printBooking(b, u);
        if (!b.isConfirmed()) {
            System.out.println("This booking is already cancelled.");
            return;
        }
        if (!in.readYesNo("Cancel booking B" + Format.pad3(b.getId()) + " (this cannot be undone)")) {
            System.out.println("Booking was NOT cancelled.");
            return;
        }
        if (b.cancel()) {
            audit(u.getUsername(), "CANCELLED B" + Format.pad3(b.getId()) + " (refund due "
                                   + b.getAmountPaid() + " EGP)");
            System.out.println("Booking cancelled. Refund due to customer: "
                               + Format.money(b.getAmountPaid()) + " EGP");
        }
    }

    static void courtStatistics() {
        int[] count = venue.confirmedCountPerCourt();
        int[] hours = venue.hoursPerCourt();
        int[] revenue = venue.revenuePerCourt();
        int[] collected = venue.collectedPerCourt();
        int totalHours = Venue.sum(hours);

        System.out.println();
        System.out.println(Format.pad("Court", 12) + Format.padLeft("Bookings", 9) + Format.padLeft("Hours", 7)
                           + Format.padLeft("Share", 8) + Format.padLeft("Revenue", 11) + Format.padLeft("Collected", 11));
        for (int c = 0; c < venue.getCourtCount(); c++) {
            double share = 0;
            if (totalHours > 0) {
                share = (double) hours[c] * 100 / totalHours;     
            }
            System.out.println(Format.pad(venue.getCourt(c).getName(), 12)
                + Format.padLeft("" + count[c], 9)
                + Format.padLeft("" + hours[c], 7)
                + Format.padLeft(Format.round1(share) + "%", 8)
                + Format.padLeft(Format.money(revenue[c]), 11)
                + Format.padLeft(Format.money(collected[c]), 11));
        }
        if (totalHours > 0) {
            System.out.println("Busiest court: " + venue.getCourt(Venue.indexOfMax(hours)).getName());
        }
    }

    static void revenueSummary() {
        int totalValue = venue.sumConfirmedTotals(0);      
        int totalPaid = venue.sumConfirmedPaid(0);
        int cancelled = venue.cancelledCount();
        int all = venue.getBookingCount();
        int confirmed = all - cancelled;

        System.out.println();
        System.out.println("--- Revenue summary ---");
        System.out.println("Confirmed bookings : " + confirmed);
        System.out.println("Booked value       : " + Format.money(totalValue) + " EGP");
        System.out.println("Collected so far   : " + Format.money(totalPaid) + " EGP");
        System.out.println("Still to collect   : " + Format.money(totalValue - totalPaid) + " EGP");
        if (confirmed > 0) {
            double average = (double) totalValue / confirmed;
            System.out.println("Average booking    : " + Format.round1(average) + " EGP");
        }
        if (all > 0) {
            double rate = (double) cancelled * 100 / all;
            System.out.println("Cancellation rate  : " + Format.round1(rate) + "%  (" + cancelled + " of " + all + ")");
        }

        System.out.println();
        System.out.println("Booked value, last 7 days (each # = 100 EGP):");
        int t = today.toDayNumber();
        for (int back = 6; back >= 0; back--) {
            int value = venue.revenueOnDay(t - back);
            int bars = value / 100;
            if (bars > 40) {
                bars = 40;
            }
            System.out.println(BookingDate.fromDayNumber(t - back) + " "
                               + Format.padLeft(Format.money(value), 7) + " " + Format.line('#', bars));
        }
    }

    static void venueSettings(User u) {
        if (!Security.isAllowed(u.getRole(), 9)) {
            System.out.println("Access denied.");
            return;
        }
        int choice;
        do {
            System.out.println();
            System.out.println("--- Venue settings ---");
            for (int i = 0; i < venue.getCourtCount(); i++) {
                System.out.println("  " + venue.getCourt(i));
            }
            System.out.println("  Minimum deposit: " + venue.getDepositPercent() + "%");
            System.out.println("1. Change a court price   2. Change deposit percentage   0. Back");
            choice = in.readInt("Choose: ", 0, 2);
            switch (choice) {
                case 1 -> {
                    int c = in.readInt("Court number: ", 1, venue.getCourtCount()) - 1;
                    int price = in.readInt("New price per hour (" + Court.MIN_PRICE + "-" + Court.MAX_PRICE + "): ",
                                           Court.MIN_PRICE, Court.MAX_PRICE);
                    if (venue.getCourt(c).setPricePerHour(price)) {
                        audit(u.getUsername(), "PRICE " + venue.getCourt(c).getName() + " set to " + price);
                        System.out.println("Price updated. (Existing bookings keep their old price.)");
                    } else {
                        System.out.println("That price was refused.");
                    }
                }
                case 2 -> {
                    int percent = in.readInt("New deposit percentage (0-100): ", 0, 100);
                    if (venue.setDepositPercent(percent)) {
                        audit(u.getUsername(), "DEPOSIT set to " + percent + "%");
                        System.out.println("Deposit updated.");
                    }
                }
                case 0 -> { }
                default -> System.out.println("Unknown option.");
            }
        } while (choice != 0);
    }

    static void manageUsers(User u) {
        if (!Security.isAllowed(u.getRole(), 10)) {
            System.out.println("Access denied.");
            return;
        }
        int choice;
        do {
            System.out.println();
            System.out.println("--- Manage users ---");
            System.out.println("1. List users   2. Add a user   3. Unlock a user   0. Back");
            choice = in.readInt("Choose: ", 0, 3);
            switch (choice) {
                case 1 -> {
                    for (int i = 0; i < users.getCount(); i++) {
                        System.out.println("  " + users.get(i));
                    }
                }
                case 2 -> addUser(u);
                case 3 -> unlockUser(u);
                case 0 -> { }
                default -> System.out.println("Unknown option.");
            }
        } while (choice != 0);
    }

    static void addUser(User owner) {
        if (users.isFull()) {
            System.out.println("The user list is full (" + UserStore.CAPACITY + " accounts).");
            return;
        }
        String username = in.readUsername("New username: ");
        if (users.find(username) != null) {
            System.out.println("That username is already used.");
            return;
        }
        System.out.println("  1. Staff (bookings and payments)   2. Owner (full access)");
        int roleChoice = in.readInt("Role: ", 1, 2);
        String role;
        switch (roleChoice) {
            case 2 -> role = Security.ROLE_OWNER;
            default -> role = Security.ROLE_STAFF;
        }
        System.out.println("Choose a TEMPORARY password. The new user must change it at first login.");
        String password = readNewPassword(username, true);
        if (password == null) {
            System.out.println("No user was created.");
            return;
        }
        users.add(new User(username, role, password, true));
        audit(owner.getUsername(), "USER CREATED " + username + " (" + role + ")");
        System.out.println("User created.");
    }

    static void unlockUser(User owner) {
        String username = in.readUsername("Username to unlock: ");
        User target = users.find(username);
        if (target == null) {
            System.out.println("No such user.");
        } else if (!target.isLocked()) {
            System.out.println("That account is not locked.");
        } else {
            target.unlock();
            audit(owner.getUsername(), "USER UNLOCKED " + target.getUsername());
            System.out.println("Account unlocked.");
        }
    }

    static void viewAuditLog(User u) {
        if (!Security.isAllowed(u.getRole(), 11)) {
            System.out.println("Access denied.");
            return;
        }
        System.out.println();
        System.out.println("--- Audit log (oldest first) ---");
        for (int i = 0; i < log.size(); i++) {
            System.out.println(log.get(i));
        }
    }

    static String readNewPassword(String username, boolean allowCancel) {
        System.out.println("Password rules: " + Security.MIN_PASSWORD + "-" + Security.MAX_PASSWORD
                           + " characters, at least one digit, one uppercase and one lowercase letter,");
        System.out.println("and it must not contain the username.");
        while (true) {
            String label = "New password: ";
            if (allowCancel) {
                label = "New password (empty to cancel): ";
            }
            String pw = in.readLine(label);
            if (allowCancel && pw.isEmpty()) {
                return null;
            }
            String problem = Security.passwordProblem(pw, username);
            if (!problem.isEmpty()) {
                System.out.println(problem);
            } else {
                String again = in.readLine("Type it again to confirm: ");
                if (pw.equals(again)) {
                    return pw;
                }
                System.out.println("The two passwords do not match.");
            }
        }
    }

    static boolean changePassword(User u) {
        String current = in.readLine("Current password (empty to cancel): ");
        if (current.isEmpty()) {
            return false;
        }
        if (!u.checkPassword(current)) {
            boolean nowLocked = u.registerFailure(canLock(u));
            audit(u.getUsername(), "PASSWORD CHANGE FAILED (wrong current password)");
            if (nowLocked) {
                audit(u.getUsername(), "ACCOUNT LOCKED after " + User.MAX_FAILED + " failed attempts");
                System.out.println("Too many failed attempts. This account is now locked.");
            } else {
                System.out.println("The current password is not correct.");
            }
            return false;
        }
        u.resetFailures();
        String newPassword = readNewPassword(u.getUsername(), true);
        if (newPassword == null) {
            return false;
        }
        if (u.checkPassword(newPassword)) {
            System.out.println("The new password must be different from the old one.");
            return false;
        }
        u.setPassword(newPassword);
        audit(u.getUsername(), "PASSWORD CHANGED");
        System.out.println("Password changed.");
        return true;
    }
}
