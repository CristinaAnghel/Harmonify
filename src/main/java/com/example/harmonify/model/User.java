/**
 * Entitate JPA care mapeaza tabela 'User' din baza de date
 * Defineste atributele utilizatorului
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "[User]")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long  userID;

    @Column(name = "Nume")
    private String userNume;

    @Column(name = "Prenume")
    private String userPrenume;

    @Column(name = "Email")
    private String userEmail;

    @Column(name = "Parola")
    private String userParola;

    @Column(name = "Data_crearii")
    private LocalDateTime userDataCrearii;

    @Column(name = "Avatar_url")
    private String userAvatarUrl;

    @Column(name = "Username")
    private String userUsername;

    public Long getUserID() {
        return userID;
    }

    public void setUserID(Long userID) {
        this.userID = userID;
    }

    public String getUserNume() {
        return userNume;
    }

    public void setUserNume(String userNume) {
        this.userNume = userNume;
    }

    public String getUserPrenume() {
        return userPrenume;
    }

    public void setUserPrenume(String userPrenume) {
        this.userPrenume = userPrenume;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getUserParola() {
        return userParola;
    }

    public void setUserParola(String userParola) {
        this.userParola = userParola;
    }

    public LocalDateTime getUserDataCrearii() {
        return userDataCrearii;
    }

    public void setUserDataCrearii(LocalDateTime userDataCrearii) {
        this.userDataCrearii = userDataCrearii;
    }

    public String getUserAvatarUrl() {
        return userAvatarUrl;
    }

    public void setUserAvatarUrl(String userAvatarUrl) {
        this.userAvatarUrl = userAvatarUrl;
    }

    public String getUserUsername() {
        return userUsername;
    }

    public void setUserUsername(String userUsername) {
        this.userUsername = userUsername;
    }
}
