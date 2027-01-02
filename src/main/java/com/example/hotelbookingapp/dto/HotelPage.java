package com.example.hotelbookingapp.dto;

import com.example.hotelbookingapp.entity.Hotel;
import org.springframework.data.domain.Page;

import java.util.List;

/** Public response fields are independent of Spring Data's internal Page implementation. */
public record HotelPage(List<Hotel> content, int page, int size, long totalElements,
                        int totalPages, boolean hasNext) {
    public static HotelPage from(Page<Hotel> result) {
        return new HotelPage(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.hasNext());
    }
}
