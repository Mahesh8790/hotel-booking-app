package com.example.hotelbookingapp.dto;

import com.example.hotelbookingapp.role.Role;

public record RoleAssignment(Role role, Long hotelId) {}
