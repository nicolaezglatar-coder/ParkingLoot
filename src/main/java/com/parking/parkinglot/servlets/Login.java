package com.parking.parkinglot.servlets;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "loginServlet", urlPatterns = {"/Login", "/LoginForm", "/LoginError"})
public class Login extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/Login".equals(path)) {
            response.sendRedirect(request.getContextPath() + "/");
        } else if (request.getDispatcherType() == DispatcherType.REQUEST) {
            response.sendRedirect(request.getContextPath() + "/Login");
        } else {
            showForm(request, response, "/LoginError".equals(path));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showForm(request, response, "/LoginError".equals(request.getServletPath()));
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, boolean failed)
            throws ServletException, IOException {
        if (failed) {
            request.setAttribute("message", "Username or password incorrect.");
        }
        request.getRequestDispatcher("/WEB-INF/pages/login.jsp").forward(request, response);
    }
}
