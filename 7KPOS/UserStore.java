public class UserStore {

    public static final int CAPACITY = 10;

    private final User[] users = new User[CAPACITY];
    private int count = 0;

    public int getCount() {
        return count;
    }

    public User get(int index) {
        if (index < 0 || index >= count) {
            return null;
        }
        return users[index];
    }

    public boolean isFull() {
        return count >= CAPACITY;
    }

    public User find(String username) {
        String wanted = username.toLowerCase();
        for (int i = 0; i < count; i++) {
            if (users[i].getUsername().equals(wanted)) {
                return users[i];
            }
        }
        return null;
    }

    public int countActiveOwnersExcept(User skip) {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (users[i] != skip && !users[i].isLocked() && users[i].getRole().equals(Security.ROLE_OWNER)) {
                total++;
            }
        }
        return total;
    }

    public boolean add(User u) {
        if (isFull() || find(u.getUsername()) != null) {
            return false;
        }
        users[count] = u;
        count++;
        return true;
    }
}
