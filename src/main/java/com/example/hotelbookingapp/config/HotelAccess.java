package com.example.hotelbookingapp.config;

import com.example.hotelbookingapp.repository.UserRepository;
import com.example.hotelbookingapp.role.Role;
import org.springframework.stereotype.Component;

@Component
public class HotelAccess {
    private final UserRepository users;

    public HotelAccess(UserRepository users) {
        this.users = users;
    }

    public boolean canManage(String phone, Long hotelId) {
        return users.findByPhone(phone)
                .filter(user -> user.getRole() == Role.MANAGER)
                .filter(user -> hotelId.equals(user.getAssignedHotelId()))
                .isPresent();
    }
}
