public class Validate {

    public static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    public static boolean isLower(char c) {
        return c >= 'a' && c <= 'z';
    }

    public static boolean isUpper(char c) {
        return c >= 'A' && c <= 'Z';
    }

    public static boolean isLetter(char c) {
        return isLower(c) || isUpper(c) || (c >= 1569 && c <= 1610);
    }

    public static boolean allDigits(String s) {
        if (s.isEmpty()) {
            return true;
        }
        if (!isDigit(s.charAt(0))) {
            return false;
        }
        return allDigits(s.substring(1));
    }

    public static boolean isValidName(String s) {
        if (s.length() < 2 || s.length() > 40) {
            return false;
        }
        if (!isLetter(s.charAt(0))) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = isLetter(c) || c == ' ' || c == '-' || c == '\'' || c == '.';
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidPhone(String s) {
        if (s.length() < 8 || s.length() > 16) {
            return false;
        }
        String digits = s;
        if (s.charAt(0) == '+') {
            digits = s.substring(1);
        }
        if (digits.length() < 8 || digits.length() > 15) {
            return false;
        }
        return allDigits(digits);
    }

    public static boolean isValidUsername(String s) {
        if (s.length() < 3 || s.length() > 20) {
            return false;
        }
        if (!(isLower(s.charAt(0)) || isUpper(s.charAt(0)))) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = isLower(c) || isUpper(c) || isDigit(c) || c == '_';
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    public static boolean isWholeNumber(String s) {
        if (s.isEmpty()) {
            return false;
        }
        int start = 0;
        if (s.charAt(0) == '-') {
            start = 1;
        }
        int digitCount = s.length() - start;
        if (digitCount < 1 || digitCount > 9) {
            return false;
        }
        return allDigits(s.substring(start));
    }

    public static int toInt(String s) {
        int start = 0;
        boolean negative = false;
        if (s.charAt(0) == '-') {
            negative = true;
            start = 1;
        }
        int value = 0;
        for (int i = start; i < s.length(); i++) {
            value = value * 10 + (s.charAt(i) - '0');
        }
        if (negative) {
            return -value;
        }
        return value;
    }
}
