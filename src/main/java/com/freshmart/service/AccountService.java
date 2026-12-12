package com.freshmart.service;

import com.freshmart.model.Admin;
import com.freshmart.model.Customer;
import com.freshmart.model.User;
import com.freshmart.persistence.Repository;
import com.freshmart.util.PasswordHasher;
import com.freshmart.validation.PatternValidator;
import com.freshmart.validation.RequiredTextValidator;
import com.freshmart.validation.ValidationException;
import com.freshmart.validation.ValidationResult;
import com.freshmart.validation.Validator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// register, login and account maintenance
public class AccountService {

    private final Repository<User, String> users;
    private final Map<String, User> byEmail = new HashMap<>();
    private final Set<String> nics = new HashSet<>();
    private final Map<String, Customer> customersById = new HashMap<>();
    private User currentUser;

    // load users into email and NIC indexes
    public AccountService(Repository<User, String> users) {
        this.users = users;
        for (User user : users.findAll()) {
            index(user);
        }
    }

    // register new customer
    public Customer register(Customer details, char[] password) {
        List<String> errors = new ArrayList<>();
        check(errors, new RequiredTextValidator("Full name"), details.getFullName());
        check(errors, PatternValidator.nic(), details.getNic());
        check(errors, PatternValidator.email(), details.getEmail());
        check(errors, PatternValidator.phone(), details.getContactNumber());
        check(errors, new RequiredTextValidator("Delivery address"), details.getDeliveryAddress());
        check(errors, PatternValidator.password(), new String(password));
        checkUnique(errors, details.getEmail(), details.getNic());
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return (Customer) saveNew(details, password);
    }

    // hash password, save and index a new user
    User saveNew(User user, char[] password) {
        user.setPasswordHash(PasswordHasher.hash(password));
        PasswordHasher.wipe(password);
        users.save(user);
        index(user);
        return user;
    }

    // validate login and set current user
    public Optional<User> login(String email, char[] password) {
        User user = byEmail.get(normalise(email));
        boolean match = user != null && PasswordHasher.verify(password, user.getPasswordHash());
        PasswordHasher.wipe(password);
        currentUser = match ? user : null;
        return Optional.ofNullable(currentUser);
    }

    // clear current user
    public void logout() {
        currentUser = null;
    }

    // logged-in user
    public Optional<User> currentUser() {
        return Optional.ofNullable(currentUser);
    }

    // update customer profile
    public void updateProfile(Customer customer, String name, String phone, String address) {
        List<String> errors = new ArrayList<>();
        check(errors, new RequiredTextValidator("Full name"), name);
        check(errors, PatternValidator.phone(), phone);
        check(errors, new RequiredTextValidator("Delivery address"), address);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        customer.setFullName(name.trim());
        customer.setContactNumber(phone.trim());
        customer.setDeliveryAddress(address.trim());
        users.save(customer);
    }

    // change password after checking the old one
    public void changePassword(User user, char[] oldPassword, char[] newPassword) {
        if (!PasswordHasher.verify(oldPassword, user.getPasswordHash())) {
            throw new ValidationException("Current password is incorrect");
        }
        ValidationResult result = PatternValidator.password().validate(new String(newPassword));
        if (!result.isValid()) {
            throw new ValidationException(result.getMessage());
        }
        user.setPasswordHash(PasswordHasher.hash(newPassword));
        PasswordHasher.wipe(oldPassword);
        PasswordHasher.wipe(newPassword);
        users.save(user);
    }

    // check email not already used
    public boolean emailTaken(String email) {
        return byEmail.containsKey(normalise(email));
    }

    // find customer by ID
    public Optional<Customer> customerById(String id) {
        return Optional.ofNullable(customersById.get(id));
    }

    // all admin accounts by name
    public List<Admin> admins() {
        List<Admin> admins = new ArrayList<>();
        for (User user : byEmail.values()) {
            if (user instanceof Admin admin) {
                admins.add(admin);
            }
        }
        admins.sort(Comparator.comparing(Admin::getFullName, String.CASE_INSENSITIVE_ORDER));
        return admins;
    }

    // run one validator and collect its error
    private <T> void check(List<String> errors, Validator<T> validator, T value) {
        ValidationResult result = validator.validate(value);
        if (!result.isValid()) {
            errors.add(result.getMessage());
        }
    }

    // check duplicate email and NIC
    private void checkUnique(List<String> errors, String email, String nic) {
        if (emailTaken(email)) {
            errors.add("An account with this email already exists");
        }
        if (nic != null && nics.contains(nic.trim().toUpperCase(Locale.ROOT))) {
            errors.add("An account with this NIC already exists");
        }
    }

    // add user to email and NIC indexes
    private void index(User user) {
        byEmail.put(normalise(user.getEmail()), user);
        if (user instanceof Customer customer) {
            nics.add(customer.getNic().trim().toUpperCase(Locale.ROOT));
            customersById.put(customer.getId(), customer);
        }
    }

    // lower-case trimmed email
    private static String normalise(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
