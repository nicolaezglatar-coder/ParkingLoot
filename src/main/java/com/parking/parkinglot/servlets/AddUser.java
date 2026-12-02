package com.parking.parkinglot.servlets;

import com.parking.parkinglot.common.UserRoles;
import com.parking.parkinglot.ejb.UsersBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

@WebServlet(name = "addUserServlet", value = "/AddUser")
@ServletSecurity(@HttpConstraint(rolesAllowed = UserRoles.WRITE_USERS))
public class AddUser extends HttpServlet {
    @Inject
    private UsersBean usersBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = readText(request, "username");
        String email = readText(request, "email");
        String password = request.getParameter("password");
        String[] selectedGroups = request.getParameterValues("user_groups");
        Set<String> groups = selectedGroups == null
                ? Set.of() : new LinkedHashSet<>(Arrays.asList(selectedGroups));

        String error = validate(username, email, password, groups);
        if (error != null) {
            request.setAttribute("formUsername", username);
            request.setAttribute("formEmail", email);
            request.setAttribute("selectedGroups", groups);
            request.setAttribute("formError", error);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showForm(request, response);
            return;
        }

        usersBean.createUser(username, email, password, groups);
        String destination = request.isUserInRole(UserRoles.READ_USERS) ? "/Users" : "/";
        response.sendRedirect(request.getContextPath() + destination);
    }

    private String validate(String username, String email, String password, Set<String> groups) {
        if (username.isBlank() || username.length() > 100) {
            return "Enter a username of up to 100 characters.";
        }
        if (email.length() > 100 || !email.matches("[^\\s@]+@[^\\s@]+")) {
            return "Enter a valid email address of up to 100 characters.";
        }
        if (password == null || password.isBlank() || password.length() > 255) {
            return "Enter a password of up to 255 characters.";
        }
        if (!UserRoles.ALL.containsAll(groups)) {
            return "Choose only the available user groups.";
        }
        if (usersBean.isUsernameOrEmailInUse(username, email)) {
            return "This username or email address is already in use.";
        }
        return null;
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activePage", "Users");
        request.setAttribute("userGroups", UserRoles.ALL);
        request.getRequestDispatcher("/WEB-INF/pages/addUser.jsp").forward(request, response);
    }

    private static String readText(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }
}
