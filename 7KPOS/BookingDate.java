public class BookingDate {

    public static final int MIN_YEAR = 2026;   
    public static final int MAX_YEAR = 2100;  

    private final int year;
    private final int month;
    private final int day;

    public BookingDate(int year, int month, int day) {
        if (isValid(year, month, day)) {
            this.year = year;
            this.month = month;
            this.day = day;
        } else {
            this.year = MIN_YEAR;
            this.month = 1;
            this.day = 1;
        }
    }

    public static boolean isLeapYear(int y) {
        return (y % 4 == 0 && y % 100 != 0) || y % 400 == 0;
    }

    public static int daysInYear(int y) {
        if (isLeapYear(y)) {
            return 366;
        }
        return 365;
    }

    public static int daysInMonth(int month, int year) {
        if (month < 1 || month > 12) {
            return 0;
        }
        if (month == 2) {
            if (isLeapYear(year)) {
                return 29;
            }
            return 28;
        }
        if (month == 4 || month == 6 || month == 9 || month == 11) {
            return 30;
        }
        return 31;
    }

    public static boolean isValid(int y, int m, int d) {
        if (y < 2000 || y > 2200) {
            return false;
        }
        if (m < 1 || m > 12) {
            return false;
        }
        return d >= 1 && d <= daysInMonth(m, y);
    }

    public int toDayNumber() {
        int n = 0;
        for (int y = 2000; y < year; y++) {
            n += daysInYear(y);
        }
        for (int m = 1; m < month; m++) {
            n += daysInMonth(m, year);
        }
        return n + (day - 1);
    }

    public static BookingDate fromDayNumber(int dayNumber) {
        int n = dayNumber;
        int y = 2000;
        while (n >= daysInYear(y)) {
            n -= daysInYear(y);
            y++;
        }
        int m = 1;
        while (n >= daysInMonth(m, y)) {
            n -= daysInMonth(m, y);
            m++;
        }
        return new BookingDate(y, m, n + 1);
    }

    public boolean equals(BookingDate other) {
        if (other == null) {
            return false;
        }
        return this.year == other.year && this.month == other.month && this.day == other.day;
    }

    public String toString() {
        return Format.pad2(day) + "/" + Format.pad2(month) + "/" + year;
    }
}
