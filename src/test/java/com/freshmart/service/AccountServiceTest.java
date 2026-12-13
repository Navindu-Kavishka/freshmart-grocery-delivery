package com.freshmart.service;

import com.freshmart.AppContext;
import com.freshmart.model.Customer;
import com.freshmart.model.Role;
import com.freshmart.model.User;
import com.freshmart.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountServiceTest {

    @TempDir
    Path dir;

    private AccountService accounts;

    // fresh seeded database
    @BeforeEach
    void setUp() {
        accounts = new AppContext(dir.resolve("test.db"), Clock.systemDefaultZone()).accounts();
    }

    // customer details helper
    private static Customer details(String email, String nic) {
        return new Customer(null, "Nimal Perera", email, null, nic, "0771234567", "12 Lake Rd, Kandy");
    }

    // register then log in with any email case
    @Test
    void registeredCustomerCanLogIn() {
        accounts.register(details("nimal@mail.lk", "200012345678"), "pass1234".toCharArray());
        Optional<User> user = accounts.login("  NIMAL@mail.lk ", "pass1234".toCharArray());
        assertTrue(user.isPresent());
        assertEquals(Role.CUSTOMER, user.get().getRole());
        assertEquals(user, accounts.currentUser());
    }

    // wrong password
    @Test
    void wrongPasswordIsRejected() {
        accounts.register(details("nimal@mail.lk", "200012345678"), "pass1234".toCharArray());
        assertTrue(accounts.login("nimal@mail.lk", "pass9999".toCharArray()).isEmpty());
        assertTrue(accounts.currentUser().isEmpty());
    }

    // seeded admin account
    @Test
    void defaultAdminCanLogIn() {
        Optional<User> admin = accounts.login("navindu.developer@gmail.com", "Admin@123".toCharArray());
        assertEquals(Role.ADMIN, admin.orElseThrow().getRole());
    }

    // duplicate email and NIC both reported
    @Test
    void duplicateEmailAndNicAreBothReported() {
        accounts.register(details("nimal@mail.lk", "912345678V"), "pass1234".toCharArray());
        ValidationException error = assertThrows(ValidationException.class,
                () -> accounts.register(details("Nimal@Mail.lk", "912345678v"), "pass1234".toCharArray()));
        assertEquals(List.of("An account with this email already exists", "An account with this NIC already exists"),
                error.getErrors());
    }

    // all field errors reported together
    @Test
    void invalidDetailsReportEveryError() {
        Customer bad = new Customer(null, " ", "not-an-email", null, "123", "12345", " ");
        ValidationException error = assertThrows(ValidationException.class,
                () -> accounts.register(bad, "short".toCharArray()));
        assertEquals(6, error.getErrors().size());
    }

    // password change needs the current password
    @Test
    void passwordChangeChecksCurrentPassword() {
        Customer customer = accounts.register(details("nimal@mail.lk", "200012345678"), "pass1234".toCharArray());
        assertThrows(ValidationException.class,
                () -> accounts.changePassword(customer, "wrong123".toCharArray(), "newpass99".toCharArray()));
        accounts.changePassword(customer, "pass1234".toCharArray(), "newpass99".toCharArray());
        assertTrue(accounts.login("nimal@mail.lk", "newpass99".toCharArray()).isPresent());
    }
}
