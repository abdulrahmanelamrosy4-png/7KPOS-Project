public class Booking {

    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELLED = "CANCELLED";

    private static int nextId = 1;

    private final int id;
    private final int courtIndex;
    private final String customerName;
    private final String customerPhone;
    private final BookingDate date;
    private final int startHour;
    private final int hours;
    private final int totalPrice;
    private int amountPaid;
    private final String source;
    private String status;

    public Booking(int courtIndex, String customerName, String customerPhone,
                   BookingDate date, int startHour, int hours,
                   int totalPrice, int amountPaid, String source) {
        this.id = nextId;
        nextId++;
        this.courtIndex = courtIndex;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.date = date;
        this.startHour = startHour;
        this.hours = hours;
        this.totalPrice = totalPrice;
        this.amountPaid = amountPaid;
        this.source = source;
        this.status = CONFIRMED;
    }

    public int getId() { return id; }
    public int getCourtIndex() { return courtIndex; }
    public String getCustomerName() { return customerName; }
    public BookingDate getDate() { return date; }
    public int getStartHour() { return startHour; }
    public int getHours() { return hours; }
    public int getEndHour() { return startHour + hours; }
    public int getTotalPrice() { return totalPrice; }
    public int getAmountPaid() { return amountPaid; }
    public int getBalance() { return totalPrice - amountPaid; }
    public String getSource() { return source; }
    public String getStatus() { return status; }

    public boolean isConfirmed() {
        return status.equals(CONFIRMED);
    }

    public boolean addPayment(int amount) {
        if (!isConfirmed()) {
            return false;
        }
        if (amount <= 0 || amount > getBalance()) {
            return false;
        }
        amountPaid += amount;
        return true;
    }

    public boolean cancel() {
        if (!isConfirmed()) {
            return false;
        }
        status = CANCELLED;
        return true;
    }

    public boolean overlaps(int otherCourt, BookingDate otherDate, int otherStart, int otherHours) {
        if (!isConfirmed()) {
            return false;
        }
        if (courtIndex != otherCourt || !date.equals(otherDate)) {
            return false;
        }
        return startHour < otherStart + otherHours && otherStart < getEndHour();
    }

    public String toLine(String courtName, boolean fullPhone) {
        String phoneShown = customerPhone;
        if (!fullPhone) {
            phoneShown = Security.mask(customerPhone, 4);
        }
        return "B" + Format.pad3(id) + "  "
             + Format.pad(courtName, 10) + " "
             + date + "  "
             + Format.hourLabel(startHour) + "-" + Format.hourLabel(getEndHour()) + "  "
             + Format.pad(customerName, 20) + " "
             + Format.pad(phoneShown, 16) + " "
             + "paid " + Format.money(amountPaid) + "/" + Format.money(totalPrice) + " EGP  "
             + status;
    }

    public String toString() {
        return "B" + Format.pad3(id) + " " + customerName + " " + date;
    }
}
