package com.example.hotelbookingapp;

import com.example.hotelbookingapp.controller.HotelController;
import com.example.hotelbookingapp.entity.Hotel;
import com.example.hotelbookingapp.repository.HotelRepository;
import com.example.hotelbookingapp.service.HotelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HotelPaginationTest {
    private final HotelRepository repository = mock(HotelRepository.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var controller = new HotelController();
        ReflectionTestUtils.setField(controller, "hotelService", new HotelService(repository));
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void noParametersKeepsTheOriginalArray() throws Exception {
        when(repository.findAll()).thenReturn(List.of());
        mvc.perform(get("/api/hotels"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(repository).findAll();
    }

    @ParameterizedTest
    @CsvSource({
            "size=2,0,2,2,1,true",
            "page=1&size=2,1,2,1,3,false",
            "page=2&size=2,2,2,0,0,false",
            "page=0,0,10,3,1,false"
    })
    void returnsRequestedWindow(String query, int page, int size, int count,
                                int firstId, boolean hasNext) throws Exception {
        var request = PageRequest.of(page, size, Sort.by("id").ascending());
        var hotels = java.util.stream.IntStream.range(firstId, firstId + count).mapToObj(id -> {
            Hotel hotel = new Hotel();
            hotel.setId((long) id);
            return hotel;
        }).toList();
        when(repository.findAll(request)).thenReturn(new PageImpl<>(hotels, request, 3));
        var result = mvc.perform(get("/api/hotels?" + query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(count))
                .andExpect(jsonPath("$.page").value(page))
                .andExpect(jsonPath("$.size").value(size))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value((3 + size - 1) / size))
                .andExpect(jsonPath("$.hasNext").value(hasNext));
        if (count > 0) {
            result.andExpect(jsonPath("$.content[0].id").value(firstId));
        }
        verify(repository).findAll(request);
    }

    @ParameterizedTest
    @CsvSource({"-1,10", "0,0", "0,101", "word,2", "2147483647,2"})
    void rejectsInvalidInputBeforeQuerying(String page, String size) throws Exception {
        mvc.perform(get("/api/hotels").param("page", page).param("size", size))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(repository);
    }
}
