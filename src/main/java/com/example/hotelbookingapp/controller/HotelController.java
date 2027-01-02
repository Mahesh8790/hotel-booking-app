package com.example.hotelbookingapp.controller;

import com.example.hotelbookingapp.entity.Hotel;
import com.example.hotelbookingapp.dto.HotelPage;
import com.example.hotelbookingapp.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * A REST controller handles HTTP requests and returns data in the response body.
 * Spring combines the class path with each method's mapping. For example,
 * {@code GET /api/hotels} calls {@link #getHotels()}.
 * {@code ResponseEntity} lets the method choose the status, headers, and body:
 * a successful lookup returns 200 with a Hotel, which Jackson writes as JSON.
 */
@RequestMapping("/api")
@RestController
public class HotelController {
    // Spring injects its HotelService instance into this field during startup.
    @Autowired
    private HotelService hotelService;

    public HotelController() {
    }

    /**
     * Lists all hotels. Jackson writes the returned list as a JSON array.
     *
     * @return 200 OK with the hotel list, or an empty array if there are no hotels
     */
    @GetMapping(value = "/hotels", params = {"!page", "!size"})
    public ResponseEntity<List<Hotel>>getHotels() {
        return new ResponseEntity<>(hotelService.getHotels(),HttpStatus.OK);
    }

    /** Supplying either paging parameter opts into the page response. */
    @GetMapping("/hotels")
    public ResponseEntity<HotelPage> getHotelPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        // JPA accepts an int offset. Multiply as long so overflow cannot bypass the check.
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(hotelService.getHotelPage(page, size));
    }

    /**
     * Saves the hotel supplied in the POST request.
     * For a JSON request, Spring MVC asks Jackson to deserialize the body
     * into a {@link Hotel} before this method runs.
     *
     * @param hotel hotel read from the JSON body by {@code @RequestBody}
     * @return 201 Created with a confirmation message after the save succeeds
     */
    @PostMapping("/hotel")
    public ResponseEntity<String>addHotel(@RequestBody Hotel hotel) {
        if(hotel.getCity() == null || hotel.getCity().isBlank()) {
            return ResponseEntity.badRequest().body("City is required");
        }
        hotelService.add(hotel);
        return new ResponseEntity<>("Hotel added successfully", HttpStatus.CREATED);
    }

    /**
     * Looks up one hotel by its database ID.
     *
     * @param id hotel ID read from the URL by {@code @PathVariable}
     * @return 200 OK with the hotel, or 404 if the ID is missing from the database
     */
    @GetMapping("/hotel/{id}")
    public ResponseEntity<Hotel> getHotelById(@PathVariable Long id) {
        Hotel hotel = hotelService.getHotel(id);
        return hotel == null ? new ResponseEntity<>(HttpStatus.NOT_FOUND)
                : new ResponseEntity<>(hotel, HttpStatus.OK);
    }

    /**
     * Replaces the name and city of the hotel identified by the URL.
     *
     * @param id hotel ID from the URL
     * @param hotel replacement details, optionally including a matching ID
     * @return 204 after saving, 400 for conflicting IDs, or 404 if the hotel is missing
     *         or either required field is null
     */
    @PutMapping("/hotel/{id}")
    @PreAuthorize("hasRole('ADMIN') or @hotelAccess.canManage(authentication.name, #id)")
    public ResponseEntity<Hotel> updateHotel(@PathVariable Long id, @RequestBody Hotel hotel) {
        // The body ID is optional. If supplied, compare its Long value with the URL ID.
        // build() sends the 400 status with an empty response body.
        if(hotel!=null && hotel.getId()!=null && !hotel.getId().equals(id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        if(hotel == null){
            return ResponseEntity.badRequest().build();
        }
        boolean isSuccess = hotelService.updateHotel(id,hotel);
        // An incomplete PUT currently also yields false and gets 404 here.
        // A missing required field is a 400 case; a missing hotel is a 404 case.
        return  isSuccess? ResponseEntity.noContent().build():ResponseEntity.notFound().build();
    }

    /**
     * Updates individual hotel details. Omitted or null fields keep their stored values.
     *
     * @param id hotel ID from the URL
     * @param htl fields to update, optionally including a matching ID
     * @return 204 after saving, 400 with a message for conflicting IDs, or 404 for a missing hotel
     */
    @PatchMapping("/hotel/{id}")
    @PreAuthorize("hasRole('ADMIN') or @hotelAccess.canManage(authentication.name, #id)")
    public ResponseEntity<String>patchHotel(@PathVariable Long id, @RequestBody Hotel htl){
        if(htl!=null && htl.getId()!=null && !htl.getId().equals(id)) {
            // body(...) includes the explanation in this 400 response for the client to read.
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Request Id's not matched");
        }
        if(htl == null){
            return ResponseEntity.badRequest().build();
        }
        boolean isSuccess = hotelService.patchHotel(id, htl);
        return  isSuccess? ResponseEntity.noContent().build():ResponseEntity.notFound().build();
    }

    /**
     * Deletes the hotel identified by the URL.
     *
     * @param id hotel ID to delete
     * @return 204 with an empty body after deletion, or 404 if the hotel does not exist
     */
    @DeleteMapping("/hotel/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Hotel>deleteHotel(@PathVariable Long id){

        if(hotelService.deleteHotel(id)){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

}
