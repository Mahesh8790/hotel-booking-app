package com.example.hotelbookingapp.entity;

import com.example.hotelbookingapp.role.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

/**
 * Represents one person's account in the hotel booking app.
 * The name identifies the person to staff, the phone number is used for contact,
 * and the role describes their responsibilities, such as guest or receptionist.
 * The phone is stored as text to preserve a leading plus sign or zero.
 * These fields are private, so another class cannot directly assign user.role.
 *
 * Hibernate loads saved users. Jackson reads and writes User JSON for the user endpoints.
 */
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * The @Enumerated annotation tells JPA how to store this Java enum in the role column.
     * EnumType.STRING stores the name, so Role.RECEPTIONIST is saved as RECEPTIONIST.
     * EnumType.ORDINAL stores the zero-based position (currently 1 for RECEPTIONIST).
     * Using the name keeps the mapping stable if the role constants are reordered.
     */
    @Enumerated(EnumType.STRING)
    private Role role;
    private Long assignedHotelId;

    public Long getAssignedHotelId() {
        return assignedHotelId;
    }

    public void setAssignedHotelId(Long assignedHotelId) {
        this.assignedHotelId = assignedHotelId;
    }
    private String name;

    // Phone identifies a login: MySQL should require a value and allow each number only once.
    @Column(nullable = false, unique = true)
    private String phone;

    /**
     * Stores the password encoder's output so login can verify a submitted password
     * with matches(rawPassword, passwordHash). Hibernate persists this field.
     * JsonIgnore keeps it out of API responses and prevents clients setting it in User JSON.
     */
    @JsonIgnore
    private String passwordHash;

    /**
     * Creates an account with the supplied contact details and role.
     * A public class lets other packages use User as a type. This public constructor
     * also lets them call new User(...). Omitting public from this constructor
     * would make it package-private, so only classes in the same package
     * could call it directly.
     *
     * @param name the person's name
     * @param phone their contact phone number
     * @param role the role assigned to this account
     */
    public User(String name, String phone, Role role) {
        this.name = name;
        this.phone = phone;
        this.role = role;
    }

    /**
     * The three-argument constructor above means Java does not generate a default one.
     * Hibernate uses this no-argument constructor, then fills the fields from the database row.
     */
    public User() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
