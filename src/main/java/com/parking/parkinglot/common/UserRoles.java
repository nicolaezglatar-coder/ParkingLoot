package com.parking.parkinglot.common;

import java.util.List;

public final class UserRoles {
    public static final String READ_CARS = "READ_CARS";
    public static final String WRITE_CARS = "WRITE_CARS";
    public static final String READ_USERS = "READ_USERS";
    public static final String WRITE_USERS = "WRITE_USERS";

    public static final List<String> ALL = List.of(READ_CARS, WRITE_CARS, READ_USERS, WRITE_USERS);

    private UserRoles() {
    }
}
