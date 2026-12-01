public class Format {

    public static String pad(String s, int width) {
        String r = s;
        while (r.length() < width) {
            r = r + " ";
        }
        return r;
    }

    public static String padLeft(String s, int width) {
        String r = s;
        while (r.length() < width) {
            r = " " + r;
        }
        return r;
    }

    public static String pad2(int n) {
        if (n < 10) {
            return "0" + n;
        }
        return "" + n;
    }

    public static String pad3(int n) {
        if (n < 10) {
            return "00" + n;
        }
        if (n < 100) {
            return "0" + n;
        }
        return "" + n;
    }

    public static String money(int amount) {
        if (amount < 0) {
            return "-" + money(-amount);
        }
        if (amount < 1000) {
            return "" + amount;
        }
        return money(amount / 1000) + "," + pad3(amount % 1000);
    }

    public static String hourLabel(int hour) {
        return pad2(hour % 24) + ":00";
    }

    public static String line(char c, int n) {
        String r = "";
        for (int i = 0; i < n; i++) {
            r = r + c;
        }
        return r;
    }

    public static double round1(double x) {
        return Math.round(x * 10) / 10.0;
    }
}
