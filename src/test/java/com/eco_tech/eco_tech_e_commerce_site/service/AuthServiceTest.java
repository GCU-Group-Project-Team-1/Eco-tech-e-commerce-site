package com.eco_tech.eco_tech_e_commerce_site.service;

import com.eco_tech.eco_tech_e_commerce_site.database.DBManager;
import com.eco_tech.eco_tech_e_commerce_site.model.User;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthServiceTest {

    private final AuthService authService = new AuthService();
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private static Map<String, Object> userRow() {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("user_id", 7);
        row.put("email", "alex@example.com");
        row.put("display_name", "Alex");
        row.put("account_type", "personal");
        row.put("joined_at", Timestamp.valueOf("2026-10-24 07:09:06"));
        return row;
    }

    // ---------- sign up checks that fail before the database is touched ----------

    @Test
    void signUpRejectsABlankName() {
        assertThatThrownBy(() -> authService.signUp("   ", "a@b.com", "password1", "password1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name");
    }

    @Test
    void signUpRejectsANameOver60Characters() {
        assertThatThrownBy(() -> authService.signUp("x".repeat(61), "a@b.com", "password1", "password1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name");
    }

    @Test
    void signUpRejectsAnEmailWithoutAnAtSign() {
        assertThatThrownBy(() -> authService.signUp("Alex", "not-an-email", "password1", "password1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");
    }

    @Test
    void signUpRejectsAPasswordUnderEightCharacters() {
        assertThatThrownBy(() -> authService.signUp("Alex", "a@b.com", "short", "short"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("8 characters");
    }

    @Test
    void signUpReportsEveryBadFieldAtOnce() {
        assertThatThrownBy(() -> authService.signUp(" ", "not-an-email", "short", "different"))
                .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.fieldErrors())
                        .containsOnlyKeys("displayName", "email", "password", "confirmPassword"));
    }

    @Test
    void signUpRejectsAPasswordOver72Characters() {
        String longPassword = "p".repeat(73);
        assertThatThrownBy(() -> authService.signUp("Alex", "a@b.com", longPassword, longPassword))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("72");
    }

    @Test
    void signUpRejectsPasswordsThatDontMatch() {
        assertThatThrownBy(() -> authService.signUp("Alex", "a@b.com", "password1", "password2"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("match");
    }

    // ---------- sign up with a fake database ----------

    @Test
    void signUpRejectsAnEmailThatIsAlreadyRegistered() {
        FakeDb fake = new FakeDb().respond(call ->
                call.method().equals("getUserByEmail") ? List.of(userRow()) : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> authService.signUp("Alex", "alex@example.com", "password1", "password1"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("already registered");
        }
        assertThat(fake.calls("createUser")).isEmpty();
    }

    @Test
    void signUpSavesAHashedPasswordAndReturnsTheNewUser() {
        int[] lookups = {0};
        // first lookup: email is free, second lookup: the row we just made
        FakeDb fake = new FakeDb().respond(call -> {
            if (call.method().equals("getUserByEmail")) {
                return lookups[0]++ == 0 ? List.of() : List.of(userRow());
            }
            return null;
        });

        User user;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            user = authService.signUp("Alex", "  Alex@Example.com ", "password1", "password1");
        }

        assertThat(user.getId()).isEqualTo(7);
        assertThat(user.getDisplayName()).isEqualTo("Alex");
        assertThat(user.getAccountType()).isEqualTo(User.AccountType.personal);

        FakeDb.Call create = fake.calls("createUser").get(0);
        assertThat(create.arg(0)).isEqualTo("alex@example.com");   // trimmed and lower-cased
        assertThat(create.arg(1)).isEqualTo("Alex");
        assertThat((String) create.arg(2)).startsWith("$2").isNotEqualTo("password1");
        assertThat(create.arg(3)).isEqualTo("personal");
    }

    // ---------- log in ----------

    private FakeDb loginDb(String storedHash) {
        return new FakeDb().respond(call -> {
            if (!call.method().equals("query")) return null;
            if (call.sql().contains("password_hash")) {
                Map<String, Object> hashRow = new LinkedHashMap<>();
                hashRow.put("password_hash", storedHash);
                return List.of(hashRow);
            }
            return List.of(userRow());
        });
    }

    @Test
    void loginWorksWithTheRightPassword() {
        FakeDb fake = loginDb(encoder.encode("correct-horse"));

        User user;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            user = authService.login("Alex@Example.com", "correct-horse");
        }

        assertThat(user).isNotNull();
        assertThat(user.getId()).isEqualTo(7);
        assertThat(user.getDisplayName()).isEqualTo("Alex");
    }

    @Test
    void loginFailsWithTheWrongPassword() {
        FakeDb fake = loginDb(encoder.encode("correct-horse"));

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThat(authService.login("alex@example.com", "wrong-password")).isNull();
        }
    }

    @Test
    void loginFailsForAnUnknownEmail() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of() : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThat(authService.login("nobody@example.com", "password1")).isNull();
        }
    }

    @Test
    void loginFailsWhenTheStoredHashIsNotBcrypt() {
        FakeDb fake = loginDb("PBKDF2$120000$abc$def");   // the other backend's format

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThat(authService.login("alex@example.com", "password1")).isNull();
        }
    }

    @Test
    void loginFailsWhenNoPasswordIsGiven() {
        FakeDb fake = loginDb(encoder.encode("correct-horse"));

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThat(authService.login("alex@example.com", null)).isNull();
        }
    }

    // ---------- get user ----------

    @Test
    void getUserBuildsAUserFromTheRow() {
        FakeDb fake = new FakeDb().respond(call ->
                call.method().equals("getUserById") ? List.of(userRow()) : null);

        User user;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            user = authService.getUser(7);
        }

        assertThat(user.getEmail()).isEqualTo("alex@example.com");
        assertThat(user.getJoinedAt()).isNotNull();
    }

    @Test
    void getUserThrowsWhenThereIsNoSuchUser() {
        FakeDb fake = new FakeDb().respond(call ->
                call.method().equals("getUserById") ? List.of() : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> authService.getUser(99))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
