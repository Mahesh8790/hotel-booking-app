package com.example.hotelbookingapp.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Jakarta Persistence (JPA) defines how Java objects map to database rows.
 * Hibernate implements JPA in this app. For example, it reads the city column
 * of a hotel row into the {@code city} field when the repository loads a hotel.
 *
 * Jackson is the Java library Spring MVC uses here to convert between JSON
 * and Java objects. Reading JSON into an object is called deserialization.
 * Since Hotel declares no constructors, Java supplies a public no-argument constructor.
 * For a PATCH body of {@code {"city":"Pune"}}, Jackson calls {@code new Hotel()} and then
 * {@code setCity("Pune")}. The service then applies that change to the stored hotel.
 *
 * On GET, Hibernate first loads the Hotel from MySQL. After the controller returns it,
 * Jackson reads {@code getCity()} to write {@code "city":"Pune"} in the HTTP response.
 * This conversion from a Java object to JSON is called serialization.
 */
@Entity
public class Hotel {
    // @Id marks the primary key. IDENTITY lets MySQL assign it when a row is inserted.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String city;
    // In IntelliJ, Alt+Insert can generate these accessors.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
