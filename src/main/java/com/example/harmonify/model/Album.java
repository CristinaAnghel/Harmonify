/**
 * Entitate JPA care mapeaza tabela 'Album' din baza de date
 * Defineste atributele albumului si relatiile cu artistii si melodiile
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "[Album]")
public class Album {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long albumId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ArtistID")
    @JsonIgnore
    private Artist artist;

    @Column(name = "Nume")
    private String albumNume;

    @Column(name = "Data_lansare")
    private LocalDate albumDataLansare;

    @Column(name = "UserID")
    private Long albumUserId;


    public int getNrAscultari() {
        return nrAscultari;
    }

    public void setNrAscultari(int nrAscultari) {
        this.nrAscultari = nrAscultari;
    }


    @Transient
    private int nrAscultari;

    public Long getAlbumUserId() {
        return albumUserId;
    }

    public void setAlbumUserId(Long albumUserId) {
        this.albumUserId = albumUserId;
    }

    public Long getAlbumId() {
        return albumId;
    }

    public void setAlbumId(Long id) {
        this.albumId = id;
    }

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    public String getAlbumNume() {
        return albumNume;
    }

    public void setAlbumNume(String albumNume) {
        this.albumNume = albumNume;
    }

    public LocalDate getAlbumDataLansare() {
        return albumDataLansare;
    }

    public void setAlbumDataLansare(LocalDate albumDataLansare) {
        this.albumDataLansare = albumDataLansare;
    }

    public String getNumeArtist() {
        return artist != null ? artist.getArtistNume() : "Artist Necunoscut";
    }
}
