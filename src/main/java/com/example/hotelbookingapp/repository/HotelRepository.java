package com.example.hotelbookingapp.repository;

import com.example.hotelbookingapp.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * A repository gives the service methods for storing and retrieving entities.
 * Spring Data JPA provides the implementation for this interface at runtime.
 * In {@code JpaRepository<Hotel, Long>}, Hotel is the entity and Long is its ID type.
 * For example, {@code findById(1L)} returns an Optional containing hotel 1
 * if it exists, or an empty Optional if the lookup finds no row.
 */
public interface HotelRepository extends JpaRepository<Hotel, Long> {

}
