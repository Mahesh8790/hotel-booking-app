package com.example.hotelbookingapp.service;

import com.example.hotelbookingapp.entity.Hotel;
import com.example.hotelbookingapp.dto.HotelPage;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.example.hotelbookingapp.repository.HotelRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

/**
 * A Spring bean is an object managed by Spring. The {@code @Service} annotation
 * makes this class discoverable as a bean for hotel operations.
 * Dependency injection means Spring supplies the objects a class needs.
 * For example, Spring passes a HotelRepository to this service's constructor
 * and injects the service into the controller's {@code @Autowired} field.
 */
@Service
public class HotelService {
    HotelRepository hotelRepository;

    // With a single constructor, Spring automatically supplies the repository parameter.
    public HotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }
    public List<Hotel> getHotels() {
        return hotelRepository.findAll();
    }

    public HotelPage getHotelPage(int page, int size) {
        var request = PageRequest.of(page, size, Sort.by("id").ascending());
        return HotelPage.from(hotelRepository.findAll(request));
    }

    public void add(Hotel hotel) {
        // With a null generated ID, save inserts a new row. POST currently allows a missing city.
        hotelRepository.save(hotel);
    }

    public Hotel getHotel(Long id) {
        Optional<Hotel> hotel = hotelRepository.findById(id);
        return hotel.orElse(null);
    }

    public boolean patchHotel(Long id, Hotel hotel) {
        // PATCH loads the stored row. An omitted or null field keeps its stored value.
        Hotel doExist = getHotel(id);
        boolean doCondistionsSatisfied = doExist!=null && (hotel.getId() == null || id.equals(hotel.getId()));
        if(doCondistionsSatisfied) {
            doExist.setName(hotel.getName() != null ? hotel.getName() : doExist.getName());
            doExist.setCity(hotel.getCity() != null ? hotel.getCity() : doExist.getCity());
            hotelRepository.save(doExist);
            return true;
        }
        else{
            return false;
        }
    }

    // ctrl shift up/down to move the method up or down
    // alt shift up/down to move the code line up or down
    public boolean updateHotel(Long id, Hotel hotel) {
        // PUT replaces both editable fields on the hotel identified by the URL.
        if(hotel.getName() != null && hotel.getCity() != null) {
            boolean isExisting = hotelRepository.existsById(id);
            boolean isIdSame = hotel.getId() == null || id.equals(hotel.getId());
            isExisting = isIdSame && isExisting;
            if(isExisting) {
                // save uses the ID on this object. Copying the URL ID prevents an accidental insert.
                if(hotel.getId() == null) hotel.setId(id);
                hotelRepository.save(hotel);
                return true;
            }
        }
        return false;
    }

    public boolean deleteHotel(Long id) {
        boolean isExisting = hotelRepository.existsById(id);
        if(isExisting){
            hotelRepository.deleteById(id);
            if(!hotelRepository.existsById(id))return true;
        }
        return false;
    }
}
