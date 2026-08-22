package com.car.service.core.exception;

public class ExceptionMessages {

    // --- Not found ---
    public static final String CAR_NOT_FOUND_BY_ID = "Car with id: %d not found";
    public static final String RENTAL_NOT_FOUND_BY_ID = "Rental with id: %d not found";
    public static final String USER_NOT_FOUND_BY_ID = "User with id: %d not found";
    public static final String ROLE_NOT_FOUND_BY_NAME = "Role: %s not found";
    public static final String PAYMENT_NOT_FOUND_BY_SESSION_ID =
            "Payment with session id: %s not found";

    // --- Conflict ---
    public static final String CAR_ALREADY_EXISTS =
            "Car with model: %s, brand: %s, type: %s already exists";
    public static final String USER_ALREADY_EXISTS_BY_EMAIL = "User with email: %s already exists";
    public static final String USER_ALREADY_HAS_ACTIVE_RENTAL =
            "User with id: %d already has active rental with id: %d";

    // --- Business logic ---
    public static final String CAR_UNAVAILABLE_FOR_RENTAL =
            "Car with id: %d is currently unavailable for rental";
    public static final String RENTAL_ALREADY_ENDED = "Rental with id: %d is already ended";
    public static final String PAYMENT_CANNOT_BE_CREATED_RENTAL_ACTIVE =
            "Payment cannot be created because rental with id: %d is still active";
    public static final String PAYMENT_SESSION_NOT_PAID =
            "Payment cannot be completed because Stripe session %s has not been paid";

    // --- Authorization ---
    public static final String USER_NOT_AUTHENTICATED = "User not logged in";
    public static final String USER_HAS_NO_RENTAL =
            "User with id: %d does not have rental with id: %d";
    public static final String USER_NO_PERMISSION_VIEW_RENTALS =
            "User with id: %d does not have permission to view rentals for other users";
    public static final String USER_NO_PERMISSION_VIEW_PAYMENTS =
            "User with id: %d does not have permission to view payments of other users";

    // --- Stripe ---
    public static final String STRIPE_SESSION_CREATE_ERROR =
            "Exception occurred while creating Stripe session: %s";
    public static final String STRIPE_PAYMENT_STATUS_ERROR =
            "Exception occurred while requesting Stripe payment status: %s";

    // --- Notification ---
    public static final String NOTIFICATION_SEND_ERROR =
            "Exception occurred while sending notification: %s";
}
