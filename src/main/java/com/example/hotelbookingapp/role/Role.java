package com.example.hotelbookingapp.role;

/**
 * Account roles and their intended responsibilities in the hotel booking app.
 *
 * GUEST books rooms and can view or cancel their own reservations.
 * RECEPTIONIST handles walk-ins, reservations, check-in, and check-out at their hotel.
 * MANAGER updates their hotel's details, sets room rates, and approves booking exceptions.
 * ADMIN manages hotel listings and user access across hotels, including assigning managers.
 */
public enum Role {
    GUEST,
    RECEPTIONIST,
    MANAGER,
    ADMIN
}
