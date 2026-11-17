package com.eco_tech.eco_tech_e_commerce_site.service;

import com.eco_tech.eco_tech_e_commerce_site.database.DBManager;
import com.eco_tech.eco_tech_e_commerce_site.model.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public User signUp(String displayName, String email, String password, String confirmPassword) {
        String name = displayName == null ? "" : displayName.trim();
        String mail = email == null ? "" : email.trim().toLowerCase();

        // collect every problem at once (keyed by the form field's name) so the page can show them all
        Map<String, String> errors = new LinkedHashMap<>();
        if (name.isEmpty() || name.length() > 60) {
            errors.put("displayName", "Enter a name (60 characters max).");
        }
        if (!mail.contains("@") || !mail.contains(".") || mail.length() > 255) {
            errors.put("email", "Enter a valid email address.");
        }
        if (password == null || password.length() < 8) {
            errors.put("password", "Your password needs at least 8 characters.");
        } else if (tooLongForBcrypt(password)) {
            errors.put("password", "Your password can be 72 characters at most.");
        }
        if (password != null && !password.equals(confirmPassword)) {
            errors.put("confirmPassword", "The two passwords don't match.");
        }
        if (!errors.isEmpty()) throw new ValidationException(errors);

        // only ask the database once everything else is fine
        if (!Sql.run(() -> DBManager.getUserByEmail(mail)).isEmpty()) {
            throw new ValidationException(Map.of("email", "That email is already registered."));
        }

        String hash = encoder.encode(password);
        Sql.run(() -> DBManager.createUser(mail, name, hash, "personal"));

        return toUser(Sql.run(() -> DBManager.getUserByEmail(mail)).get(0));
    }

    // returns null if the email or password is wrong
    public User login(String email, String password) {
        String mail = email == null ? "" : email.trim().toLowerCase();

        // DBManager's user reads leave the hash out, so ask for it directly here
        List<Map<String, Object>> rows = Sql.run(() -> DBManager.query(
                "SELECT user_id, display_name, email FROM users WHERE email = ?", mail));
        if (rows.isEmpty() || password == null || tooLongForBcrypt(password)) return null;

        List<Map<String, Object>> hashRows = Sql.run(() -> DBManager.query(
                "SELECT password_hash FROM users WHERE email = ?", mail));
        String hash = (String) hashRows.get(0).get("password_hash");

        // users that were added straight into the sql file may not have a bcrypt hash
        if (hash == null || !hash.startsWith("$2") || !encoder.matches(password, hash)) return null;

        return toUser(rows.get(0));
    }

    public User getUser(Integer id) {
        List<Map<String, Object>> rows = Sql.run(() -> DBManager.getUserById(id));
        if (rows.isEmpty()) throw new IllegalArgumentException("No user with id " + id);
        return toUser(rows.get(0));
    }

    private User toUser(Map<String, Object> row) {
        User user = new User();
        user.setId(Sql.toInt(row.get("user_id")));
        user.setEmail((String) row.get("email"));
        user.setDisplayName((String) row.get("display_name"));
        if (row.get("account_type") != null) {
            user.setAccountType(User.AccountType.valueOf(row.get("account_type").toString()));
        }
        user.setJoinedAt(Sql.toDateTime(row.get("joined_at")));
        return user;
    }

    // bcrypt only looks at the first 72 bytes of a password, and Spring refuses longer ones
    private static boolean tooLongForBcrypt(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > 72;
    }
}
