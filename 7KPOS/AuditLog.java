public class AuditLog {

    public static final int CAPACITY = 500;

    private final String[] entries = new String[CAPACITY];
    private int total = 0;

    public void add(String entry) {
        entries[total % CAPACITY] = entry;
        total++;
    }
    public int size() {
        if (total < CAPACITY) {
            return total;
        }
        return CAPACITY;
    }
    public String get(int i) {
        if (i < 0 || i >= size()) {
            return "";
        }
        int first = 0;
        if (total > CAPACITY) {
            first = total % CAPACITY;
        }
        return entries[(first + i) % CAPACITY];
    }
}
