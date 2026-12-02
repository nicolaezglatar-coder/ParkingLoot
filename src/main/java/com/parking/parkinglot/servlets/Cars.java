package com.parking.parkinglot.servlets;

import com.parking.parkinglot.common.UserRoles;
import com.parking.parkinglot.ejb.CarsBean;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.HttpMethodConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "carsServlet", value = "/Cars")
@ServletSecurity(value = @HttpConstraint(rolesAllowed = UserRoles.READ_CARS),
        httpMethodConstraints = @HttpMethodConstraint(value = "POST", rolesAllowed = UserRoles.WRITE_CARS))
public class Cars extends HttpServlet {
    @Inject
    private CarsBean carsBean;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activePage", "Cars");
        request.setAttribute("numberOfFreeParkingSpots", 10);
        request.setAttribute("cars", carsBean.findAllCars());
        request.getRequestDispatcher("/WEB-INF/pages/cars.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String[] selectedIds = request.getParameterValues("car_ids");
        if (selectedIds != null) {
            List<Long> carIds = new ArrayList<>(selectedIds.length);
            for (String selectedId : selectedIds) {
                Long carId = CarForm.parseId(selectedId);
                if (carId == null) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }
                if (!carIds.contains(carId)) {
                    carIds.add(carId);
                }
            }
            carsBean.deleteCarsByIds(carIds);
        }
        String destination = request.isUserInRole(UserRoles.READ_CARS) ? "/Cars" : "/";
        response.sendRedirect(request.getContextPath() + destination);
    }
}
