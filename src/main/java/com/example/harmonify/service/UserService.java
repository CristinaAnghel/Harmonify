/**
 * Clasa de serviciu care contine logica de gestionare a utilizatorului
 * Se ocupa de validarea datelor si apelarea repository-ului
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.service;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.User;
import com.example.harmonify.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User findUser(String email, String parola) {
        Map<String,String> errors = new HashMap<>();

        User userGasit = userRepository.findByUserEmail(email);

        if(userGasit == null) {
            errors.put("email","Email nu se potriveste");
            throw new ValidationUserException(errors);
        }

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] hashedPassword = md.digest(parola.getBytes(StandardCharsets.UTF_8));

            String hashString = Base64.getEncoder().encodeToString(hashedPassword);

            if(!hashString.equals(userGasit.getUserParola())) {
                errors.put("parola","Parola nu se potriveste");
            }

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }

        if (!errors.isEmpty()) {
            throw new ValidationUserException(errors);
        }

        return userGasit;
    }


    public User createUser(User user) {
        Map<String, String> errors = new HashMap<>();

        if (user.getUserNume() == null || user.getUserNume().trim().isEmpty()) {
            errors.put("nume", "Numele trebuie completat");
        } else if (user.getUserNume().length() < 3) {
            errors.put("nume", "Numele trebuie sa contina minim 3 caractere!");
        }

        if (user.getUserPrenume() == null || user.getUserPrenume().trim().isEmpty()) {
            errors.put("prenume", "Prenumele trebuie completat!");
        } else if (user.getUserPrenume().length() < 3) {
            errors.put("prenume", "Prenumele trebuie sa contina minim 3 caractere!");
        }


        if (user.getUserEmail() == null || user.getUserEmail().trim().isEmpty()) {
            errors.put("email", "Email trebuie completat!\n");
        } else {
            User userOpt = userRepository.findByUserEmail(user.getUserEmail());

            if (userOpt != null) {
                errors.put("email", "Exista deja cont cu acest email!");
            }

            if (!errors.containsKey("email")) {
                String mesajEmail = "Emailul trebuie sa contina:\n";
                boolean formatGresit = false;

                if (user.getUserEmail().contains(" ")) {
                    mesajEmail += "- fara spatii\n";
                    formatGresit = true;
                }

                if (user.getUserEmail().contains("..")) {
                    mesajEmail += "- fara puncte consecutive (..)\n";
                    formatGresit = true;
                }

                if (user.getUserEmail() != null && !user.getUserEmail().contains("@")) {
                    mesajEmail += "- @\n";
                }

                String regexStrict = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z]+\\.[a-zA-Z]{2,}$";

                if (!user.getUserEmail().matches(regexStrict)) {
                    if (!user.getUserEmail().matches("^[a-zA-Z0-9].*")) {
                        mesajEmail += "- sa nu inceapa cu caracter special\n";
                    } else {
                        mesajEmail += "- format corect (ex: nume@domeniu.ro)\n";
                    }
                    formatGresit = true;
                }

                if (formatGresit) {
                    errors.put("email", mesajEmail);
                }
            }
        }

            if (user.getUserParola() == null || user.getUserParola().trim().isEmpty()) {
                errors.put("parola", "Parola trebuie completata!\n");
            } else {
                String mesajParola = "Parola trebuie sa contina:\n";

                if (user.getUserParola() != null && user.getUserParola().length() < 5) {
                    mesajParola += "- minim 5 caractere.\n ";
                }
                if (user.getUserParola() != null && !user.getUserParola().matches(".*\\d.*")) {
                    mesajParola += "- minim o cifră.\n "; // \d inseamna digit (cifra)
                }
                if (user.getUserParola() != null && !user.getUserParola().matches(".*[A-Z].*")) {
                    mesajParola += "- minim o literă mare.\n ";
                }
                if (user.getUserParola() != null && !user.getUserParola().matches(".*[a-z].*")) {
                    mesajParola += "- minim o litera mica\n";
                }
                if (user.getUserParola() != null && !user.getUserParola().matches(".*[!-/:-@\\[-`{-~].*")) {
                    mesajParola += "- minim un caracter special\n";
                }

                if (!mesajParola.equals("Parola trebuie sa contina:\n")) {
                    errors.put("parola", mesajParola);
                }
            }

            if (!errors.isEmpty()) {
                throw new ValidationUserException(errors);
            }

            try {
                MessageDigest md = MessageDigest.getInstance("SHA-512");
                byte[] hashedPassword = md.digest(user.getUserParola().getBytes(StandardCharsets.UTF_8));

                String hashString = Base64.getEncoder().encodeToString(hashedPassword);

                user.setUserParola(hashString);

            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }


            if (user.getUserDataCrearii() == null) {
                user.setUserDataCrearii(LocalDateTime.now());
            }

            user.setUserUsername(user.getUserPrenume().trim() + " " + user.getUserNume().trim());

            return userRepository.save(user);
        }



    public User updateUser(User user){
        User userOld = userRepository.findById(user.getUserID()).orElseThrow(() -> new RuntimeException("Userul nu exista!"));

        if(user.getUserUsername() != null) {
            userOld.setUserUsername(user.getUserUsername().trim());
        }

        if(user.getUserAvatarUrl() != null) {
            userOld.setUserAvatarUrl(user.getUserAvatarUrl().trim());
        }

        return userRepository.save(userOld);
    }
}
