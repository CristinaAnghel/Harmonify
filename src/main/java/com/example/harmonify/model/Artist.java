/**
 * Entitate JPA care mapeaza tabela 'Artist' din baza de date
 * Defineste atributele artistului si relatiile cu albumele si melodiile
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "[Artist]")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Artist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long artistID;

    @Column(name = "Nume")
    private String artistNume;

    @Column(name = "Avatar_url")
    private String artistAvatarUrl;

    @Column(name = "UserID")
    private Long artistUserID;

    @OneToMany(mappedBy = "artist", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Melodii> melodii = new ArrayList<>();

    @OneToMany(mappedBy = "artist", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Album> albume = new ArrayList<>();

    @Transient
    private int nrAscultari;

    public List<Melodii> getMelodii() {
        return melodii;
    }

    public void setMelodii(List<Melodii> melodii) {
        this.melodii = melodii;
    }

    public List<Album> getAlbume() {
        return albume;
    }

    public void setAlbume(List<Album> albume) {
        this.albume = albume;
    }

    public int getNrAscultari() {
        return nrAscultari;
    }

    public void setNrAscultari(int nrAscultari) {
        this.nrAscultari = nrAscultari;
    }

    public Long getArtistUserID() {
        return artistUserID;
    }

    public void setArtistUserID(Long userID) {
        this.artistUserID = userID;
    }

    public Long getArtistID() {
        return artistID;
    }

    public void setArtistID(Long artistID) {
        this.artistID = artistID;
    }

    public String getArtistNume() {
        return artistNume;
    }

    public void setArtistNume(String artistName) {
        this.artistNume = artistName;
    }

    public String getArtistAvatarUrl() {
        return artistAvatarUrl;
    }

    public void setArtistAvatarUrl(String artistAvatarUrl) {
        this.artistAvatarUrl = artistAvatarUrl;
    }
}
