/**
 * Controler REST care expune endpoint-uri pentru gestionarea utilizatorilor
 * Include metode pentru adaugare, modificare, stergere, sortare și cautare
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.controller;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.User;
import com.example.harmonify.repository.UserRepository;
import com.example.harmonify.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }


    @PostMapping("/login")
    public ResponseEntity<?> getUserByEmail(@RequestBody User user) {
        try{
            User foundUser = userService.findUser(user.getUserEmail(), user.getUserParola());
            return ResponseEntity.ok(foundUser);
        }catch(ValidationUserException e){
            return ResponseEntity.badRequest().body(e.getErrors());
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> save(@RequestBody User user){
        try{
            User savedUser = userService.createUser(user);
            return ResponseEntity.ok(savedUser);
        }catch(ValidationUserException e){
            return ResponseEntity.badRequest().body(e.getErrors());
        }
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateUser(@RequestBody User user){
        try{
            User updatedUser = userService.updateUser(user);
            return ResponseEntity.ok(updatedUser);
        }catch(Exception e) {
            return ResponseEntity.badRequest().body("err backend" + e.getMessage());
            }
    }
}
