package com.example.hotelbookingapp.service;

import com.example.hotelbookingapp.dto.SignupRequest;
import com.example.hotelbookingapp.dto.RoleAssignment;
import com.example.hotelbookingapp.repository.HotelRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.example.hotelbookingapp.entity.User;
import com.example.hotelbookingapp.repository.UserRepository;
import com.example.hotelbookingapp.role.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    // Spring Data finds UserRepository because it extends JpaRepository and registers
    // a proxy that implements it. @Autowired injects that bean here for calls like findAll().
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HotelRepository hotels;

    @Transactional
    public void assignRole(Long id, RoleAssignment assignment) {
        User account = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Role role = assignment.role();
        boolean needsHotel = role == Role.MANAGER || role == Role.RECEPTIONIST;
        if (role == null || needsHotel != (assignment.hotelId() != null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Staff assignments require a hotel ID");
        }
        if (needsHotel && !hotels.existsById(assignment.hotelId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found");
        }
        account.setRole(role);
        account.setAssignedHotelId(assignment.hotelId());
    }

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> getUsers(){
        return userRepository.findAll();
    }

    public void signup(SignupRequest request) {
        User user = new User(request.name(), request.phone(), Role.GUEST);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        userRepository.save(user);
    }

    public boolean update(Long id, User user) {
        Optional<User> optionalUser = userRepository.findById(id);
        if(!optionalUser.isPresent()){
            return false;
        }
        User oldUser = optionalUser.get();
        user.setRole(oldUser.getRole());
        user.setAssignedHotelId(oldUser.getAssignedHotelId());
        // Jackson leaves passwordHash null in the incoming profile. Keep the stored hash before saving.
        user.setPasswordHash(oldUser.getPasswordHash());
        userRepository.save(user);
        return true;
    }

    public boolean patch(Long id, User user) {
        if(!isUserExists(id))return false;
        User existing = userRepository.findById(id).get();
        existing.setName(user.getName()!=null ? user.getName() : existing.getName());
        existing.setPhone(user.getPhone()!=null ? user.getPhone() : existing.getPhone());
        userRepository.save(existing);
        return true;
    }

    public boolean isUserExists(Long id) {
        boolean isExisting = userRepository.existsById(id);
        if(!isExisting) {
            return false; //user not exists.
        }
        return true;
    }

    public boolean delete(Long id) {
        if(!isUserExists(id))return false;
        userRepository.deleteById(id);
        return true;
    }

    public User getUser(Long id) {
        if(!isUserExists(id))return null;
        Optional<User> user = userRepository.findById(id);
        return user.orElse(null);
    }
}
