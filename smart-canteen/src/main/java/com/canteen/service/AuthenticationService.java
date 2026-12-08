package com.canteen.service;

import com.canteen.dao.UserDAO;
import com.canteen.model.Student;
import com.canteen.model.User;
import com.canteen.util.CanteenException;
import com.canteen.util.DbErrors;
import com.canteen.util.PasswordUtil;
import com.canteen.util.ValidationUtil;
import java.sql.SQLException;
import java.util.Optional;

public class AuthenticationService {
    private final UserDAO userDAO = new UserDAO();

    /** Registers a new STUDENT. (Admins can only be created directly in the database.) */
    public void register(String name, String email, String phone, String password, String confirm)
            throws CanteenException {
        if (!ValidationUtil.isValidName(name))
            throw new CanteenException("Enter a valid full name (letters and spaces only).");
        if (!ValidationUtil.isValidEmail(email))
            throw new CanteenException("Enter a valid email address, e.g. name@college.edu.");
        if (!ValidationUtil.isValidPhone(phone))
            throw new CanteenException("Phone number must be exactly 10 digits.");
        if (!ValidationUtil.isValidPassword(password))
            throw new CanteenException("Password must be at least 6 characters long.");
        if (!password.equals(confirm))
            throw new CanteenException("Password and confirm password do not match.");
        try {
            if (userDAO.emailExists(email))
                throw new CanteenException("An account with this email already exists.");
            userDAO.insert(new Student(name.trim(), email.trim(), PasswordUtil.hash(password), phone.trim()));
        } catch (SQLException e) {
            if (DbErrors.isConstraintViolation(e))
                throw new CanteenException("An account with this email already exists.", e);
            throw DbErrors.wrap(e);
        }
    }

    /**
     * @param expectedRole "STUDENT" or "ADMIN" - the login tab the user chose
     */
    public User login(String email, String password, String expectedRole) throws CanteenException {
        if (!ValidationUtil.isValidEmail(email) || ValidationUtil.isBlank(password))
            throw new CanteenException("Enter your email and password.");
        try {
            Optional<User> found = userDAO.findByEmail(email);
            // same message for "no such user" and "wrong password" so attackers learn nothing
            if (found.isEmpty() || !PasswordUtil.verify(password, found.get().getPasswordHash()))
                throw new CanteenException("Invalid email or password.");
            User user = found.get();
            if (!user.getRole().equals(expectedRole)) {
                throw new CanteenException("ADMIN".equals(expectedRole)
                        ? "This account is not an administrator account."
                        : "This is an administrator account. Please use the Admin tab to log in.");
            }
            Session.login(user);
            return user;
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public void logout() { Session.logout(); }
}
