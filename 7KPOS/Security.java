public class Security {

    public static final String ROLE_OWNER = "OWNER";
    public static final String ROLE_STAFF = "STAFF";

    public static final int MIN_PASSWORD = 8;
    public static final int MAX_PASSWORD = 64;

    public static String newSalt() {
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        String salt = "";
        for (int i = 0; i < 12; i++) {
            int index = (int) (Math.random() * chars.length());
            salt = salt + chars.charAt(index);
        }
        return salt;
    }

    public static long hash(String salt, String password) {
        String data = salt + ":" + password;
        long h1 = 17;
        long h2 = 31;
        for (int round = 0; round < 2000; round++) {
            for (int i = 0; i < data.length(); i++) {
                int c = data.charAt(i);
                h1 = (h1 * 131 + c + round) % 1000000007L;
                h2 = (h2 * 257 + c * (i + 1)) % 998244353L;
            }
        }
        return h1 * 998244353L + h2;
    }

    public static int countDigits(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (Validate.isDigit(s.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    public static int countUpper(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (Validate.isUpper(s.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    public static int countLower(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (Validate.isLower(s.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    public static String passwordProblem(String pw, String username) {
        if (pw.length() < MIN_PASSWORD) {
            return "Password must be at least " + MIN_PASSWORD + " characters.";
        }
        if (pw.length() > MAX_PASSWORD) {
            return "Password must be at most " + MAX_PASSWORD + " characters.";
        }
        if (countDigits(pw) < 1) {
            return "Password needs at least one digit.";
        }
        if (countUpper(pw) < 1) {
            return "Password needs at least one uppercase letter.";
        }
        if (countLower(pw) < 1) {
            return "Password needs at least one lowercase letter.";
        }
        if (pw.toLowerCase().contains(username.toLowerCase())) {
            return "Password must not contain the username.";
        }
        return "";
    }

  
    public static boolean isAllowed(String role, int action) {
        return switch (action) {
            case 1, 2, 3, 4, 5, 12 -> role.equals(ROLE_OWNER) || role.equals(ROLE_STAFF);
            case 6, 7, 8, 9, 10, 11 -> role.equals(ROLE_OWNER);
            default -> false;
        };
    }

    public static String mask(String s) {
        return mask(s, 0);
    }

    public static String mask(String s, int visible) {
        int shown = visible;
        if (shown < 0 || shown > s.length()) {
            shown = 0;
        }
        int hidden = s.length() - shown;
        String result = "";
        for (int i = 0; i < hidden; i++) {
            result = result + "*";
        }
        return result + s.substring(hidden);
    }
}
