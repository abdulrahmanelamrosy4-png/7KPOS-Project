public class Court {

    public static final int MIN_PRICE = 50;
    public static final int MAX_PRICE = 5000;

    private final String name;
    private int pricePerHour;

    public Court(String name, int pricePerHour) {
        this.name = name;
        this.pricePerHour = pricePerHour;
    }

    public String getName() {
        return name;
    }

    public int getPricePerHour() {
        return pricePerHour;
    }

    public boolean setPricePerHour(int price) {
        if (price < MIN_PRICE || price > MAX_PRICE) {
            return false;
        }
        this.pricePerHour = price;
        return true;
    }

    public String toString() {
        return name + " (" + Format.money(pricePerHour) + " EGP/hour)";
    }
}
