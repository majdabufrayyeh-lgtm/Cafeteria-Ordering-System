import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Registration (R1), sign-in (R2) and password changes (R19). */
final class AccountService {
    private static final int MIN_PASSWORD = 6;
    private static final int MAX_PASSWORD = 20;
    private static final String EMAIL_PATTERN = "^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$";

    private final Map<String, CafeteriaService.User> users = new LinkedHashMap<>();
    private String signedInEmail;

    String register(String name, String email, String password) {
        if (isBlank(name)) return "Name is required";
        if (isBlank(email)) return "Email is required";
        String key = normalize(email);
        if (!key.matches(EMAIL_PATTERN)) return "Invalid email format";
        String lengthError = passwordLengthError(password);
        if (lengthError != null) return lengthError;
        if (users.containsKey(key)) return "Email already registered";
        add(name.trim(), key, password, "CUSTOMER");
        signedInEmail = key;
        return "Registration successful";
    }

    String login(String email, String password) {
        if (isBlank(email) || isBlank(password)) return "Email and password are required";
        CafeteriaService.User user = users.get(normalize(email));
        if (user == null || !PasswordHasher.matches(password, user.passwordValue())) {
            return "Invalid email or password";
        }
        signedInEmail = user.email;
        return "Login successful";
    }

    String changePassword(String current, String next, String confirmation) {
        CafeteriaService.User user = currentUser();
        if (user == null) return "Please log in";
        if (current == null || !PasswordHasher.matches(current, user.passwordValue())) {
            return "Current password is incorrect";
        }
        String lengthError = passwordLengthError(next);
        if (lengthError != null) return lengthError;
        if (next.equals(current)) return "New password must be different";
        if (!next.equals(confirmation)) return "Passwords do not match";
        user.setPassword(PasswordHasher.hash(next));
        return "Password changed successfully";
    }

    /** Adds an account; an already hashed password (from the database) is kept as is. */
    void add(String name, String email, String password, String role) {
        String raw = password == null ? "" : password;
        String stored = PasswordHasher.isHashed(raw) ? raw : PasswordHasher.hash(raw);
        users.put(email, new CafeteriaService.User(name, email, stored, role));
    }

    void clear() { users.clear(); }
    Collection<CafeteriaService.User> all() { return Collections.unmodifiableCollection(users.values()); }
    String signedInEmail() { return signedInEmail; }
    void setSignedInEmail(String email) { signedInEmail = email; }
    boolean isSignedIn() { return currentUser() != null; }
    boolean isAdmin() { return hasRole("ADMIN"); }
    boolean isStaff() { return hasRole("ADMIN") || hasRole("STAFF"); }

    private boolean hasRole(String role) {
        CafeteriaService.User user = currentUser();
        return user != null && role.equals(user.role);
    }

    private CafeteriaService.User currentUser() {
        return signedInEmail == null ? null : users.get(signedInEmail);
    }

    private static String passwordLengthError(String password) {
        if (password == null || password.length() < MIN_PASSWORD) return "Password too short";
        if (password.length() > MAX_PASSWORD) return "Password too long";
        return null;
    }

    private static boolean isBlank(String text) { return text == null || text.isBlank(); }
    private static String normalize(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
