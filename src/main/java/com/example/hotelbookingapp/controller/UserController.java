package com.example.hotelbookingapp.controller;

import com.example.hotelbookingapp.dto.SignupRequest;
import com.example.hotelbookingapp.dto.RoleAssignment;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.dao.DataIntegrityViolationException;
import com.example.hotelbookingapp.entity.User;
import com.example.hotelbookingapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserController {
    @Autowired
    UserService userService;

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @PatchMapping("/user/{id}/role")
    public ResponseEntity<Void> assignRole(@PathVariable Long id, @RequestBody RoleAssignment assignment) {
        userService.assignRole(id, assignment);
        return ResponseEntity.noContent().build();
    }
    // ResponseEntity<List<User>> declares a list body. ResponseEntity<?> allows
    // either a list or a text message. With no rows, findAll() returns an empty list.
    @GetMapping("/users")
    public ResponseEntity<?>getUsers() {
        List<User> users = userService.getUsers();
        return users.isEmpty()
                ? ResponseEntity.ok("No data found")
                : ResponseEntity.ok(users);
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        User user = userService.getUser(id);
        return user != null ? ResponseEntity.ok().body(user): ResponseEntity.notFound().build();
    }

//    @PostMapping("/user"), here signup is nothing but saving the user
    @PostMapping("/signup")
//    public ResponseEntity<User> save(@RequestBody User user){
    public ResponseEntity<Void> signup(@RequestBody SignupRequest request){

        if(request.phone() == null || request.phone().isBlank() || request.phone().length() > 255
                || request.name() == null || request.name().isBlank() || request.name().length() > 255
                || request.password() == null || request.password().isBlank()
                || request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72){
            return ResponseEntity.badRequest().build();
        }
        try {
            userService.signup(request);
        } catch (DataIntegrityViolationException duplicate) {
            return ResponseEntity.status(409).build();
        }
        return ResponseEntity.status(201).build();
    }

    @PutMapping("/user/{id}")
    public ResponseEntity<User> update(@PathVariable Long id, @RequestBody User user){
        // Both IDs are Long objects: equals() compares their values, while == compares references.
        // For two primitive long values, == compares their numeric values.
        if(user!=null && user.getId()!=null && !user.getId().equals(id)){
            return ResponseEntity.badRequest().build();
        }
        if(user!=null && user.getId() ==null){
            user.setId(id);
        }
        boolean success = userService.update(id, user);
        return success ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }


    @PatchMapping("/user/{id}")
    public ResponseEntity<User> patch(@PathVariable Long id, @RequestBody User user){
        if(user!=null && user.getId()!=null && !user.getId().equals(id)){
            return ResponseEntity.badRequest().build();
        }
        if(user!=null && user.getId() ==null){
            user.setId(id);
        }
        boolean success = userService.patch(id, user);
        return success ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String>delete(@PathVariable Long id){
        boolean deleted = userService.delete(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

}
