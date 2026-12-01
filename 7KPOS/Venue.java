public class Venue {

    public static final int OPEN_HOUR = 8;      
    public static final int CLOSE_HOUR = 24;     
    public static final int SLOTS = CLOSE_HOUR - OPEN_HOUR;   
    public static final int MAX_BOOKINGS = 500;
    public static final int MAX_HOURS_PER_BOOKING = 4;

    private final String name;
    private final Court[] courts;
    private final Booking[] bookings = new Booking[MAX_BOOKINGS];
    private int bookingCount = 0;
    private int depositPercent = 20;            

    public Venue(String name) {
        this.name = name;
        courts = new Court[3];
        courts[0] = new Court("PS5", 250);
        courts[1] = new Court("Ping Pong", 300);
        courts[2] = new Court("Billiard", 300);
    }

    public String getName() { return name; }
    public int getCourtCount() { return courts.length; }
    public int getBookingCount() { return bookingCount; }
    public int getDepositPercent() { return depositPercent; }

    public Court getCourt(int index) {
        if (index < 0 || index >= courts.length) {
            return null;
        }
        return courts[index];
    }

    public Booking getBooking(int index) {
        if (index < 0 || index >= bookingCount) {
            return null;
        }
        return bookings[index];
    }

    public boolean setDepositPercent(int percent) {
        if (percent < 0 || percent > 100) {
            return false;
        }
        depositPercent = percent;
        return true;
    }

    public int requiredDeposit(int total) {
        return (total * depositPercent + 99) / 100;
    }

    public boolean isFull() {
        return bookingCount >= MAX_BOOKINGS;
    }

    public boolean addBooking(Booking b) {
        if (isFull()) {
            return false;
        }
        bookings[bookingCount] = b;
        bookingCount++;
        return true;
    }

    public boolean hasConflict(int courtIndex, BookingDate date, int start, int hours) {
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].overlaps(courtIndex, date, start, hours)) {
                return true;
            }
        }
        return false;
    }

    public int findBookingIndex(int id) {
        return findFrom(id, 0);
    }

    private int findFrom(int id, int index) {
        if (index >= bookingCount) {
            return -1;
        }
        if (bookings[index].getId() == id) {
            return index;
        }
        return findFrom(id, index + 1);
    }

    public int sumConfirmedTotals(int index) {
        if (index >= bookingCount) {
            return 0;
        }
        int here = 0;
        if (bookings[index].isConfirmed()) {
            here = bookings[index].getTotalPrice();
        }
        return here + sumConfirmedTotals(index + 1);
    }

    public int sumConfirmedPaid(int index) {
        if (index >= bookingCount) {
            return 0;
        }
        int here = 0;
        if (bookings[index].isConfirmed()) {
            here = bookings[index].getAmountPaid();
        }
        return here + sumConfirmedPaid(index + 1);
    }

   
    public int[][] buildGrid(BookingDate date) {
        int[][] grid = new int[courts.length][SLOTS];
        for (int i = 0; i < bookingCount; i++) {
            Booking b = bookings[i];
            if (b.isConfirmed() && b.getDate().equals(date)) {
                for (int h = b.getStartHour(); h < b.getEndHour(); h++) {
                    if (b.getBalance() == 0) {
                        grid[b.getCourtIndex()][h - OPEN_HOUR] = 2;
                    } else {
                        grid[b.getCourtIndex()][h - OPEN_HOUR] = 1;
                    }
                }
            }
        }
        return grid;
    }

    public int[] confirmedCountPerCourt() {
        int[] result = new int[courts.length];
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].isConfirmed()) {
                result[bookings[i].getCourtIndex()]++;
            }
        }
        return result;
    }

    public int[] hoursPerCourt() {
        int[] result = new int[courts.length];
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].isConfirmed()) {
                result[bookings[i].getCourtIndex()] += bookings[i].getHours();
            }
        }
        return result;
    }

    public int[] revenuePerCourt() {
        int[] result = new int[courts.length];
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].isConfirmed()) {
                result[bookings[i].getCourtIndex()] += bookings[i].getTotalPrice();
            }
        }
        return result;
    }

    public int[] collectedPerCourt() {
        int[] result = new int[courts.length];
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].isConfirmed()) {
                result[bookings[i].getCourtIndex()] += bookings[i].getAmountPaid();
            }
        }
        return result;
    }

    public int cancelledCount() {
        int count = 0;
        for (int i = 0; i < bookingCount; i++) {
            if (!bookings[i].isConfirmed()) {
                count++;
            }
        }
        return count;
    }

    public int revenueOnDay(int dayNumber) {
        int sum = 0;
        for (int i = 0; i < bookingCount; i++) {
            if (bookings[i].isConfirmed() && bookings[i].getDate().toDayNumber() == dayNumber) {
                sum += bookings[i].getTotalPrice();
            }
        }
        return sum;
    }

    public static int indexOfMax(int[] arr) {
        int best = 0;
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] > arr[best]) {
                best = i;
            }
        }
        return best;
    }

    public static int sum(int[] arr) {
        int s = 0;
        for (int i = 0; i < arr.length; i++) {
            s += arr[i];
        }
        return s;
    }
}
