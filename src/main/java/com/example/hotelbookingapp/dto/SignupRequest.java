package com.example.hotelbookingapp.dto;

/**
 * A Data Transfer Object (DTO) is a Java object that carries values from one part
 * of an application to another. Think of this request DTO as a signup form:
 * one completed form carries one guest's name, phone, and password.
 *
 * Once the controller accepts this type as its request body, Jackson will turn
 * the incoming JSON into a SignupRequest. The service can read request.phone()
 * to get the submitted phone number. The User entity represents the stored account,
 * which also needs a generated ID, a server-assigned role, and a password hash.
 *
 * DTO describes the job this type does. A record is the Java language feature
 * we use to implement it; Java generates the constructor and field accessors.
 */
public record SignupRequest(String name, String phone, String password) {
}
