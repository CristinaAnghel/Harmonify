/**
 * Entitate JPA care mapeaza tabela 'Playlist' din baza de date
 * Defineste atributele playlistului
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "[Playlist]")
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long playlistId;

    @Column(name = "Nume")
    private String playlistNume;

    @Column(name = "Nr_ascultari")
    private int playlistNrascultari;

    @Column(name = "UserID")
    private Long playlistUserId;

    @Column(name = "Data_crearii")
    private LocalDateTime playlistDataCrearii;

    @Column(name = "Descriere")
    private String playlistDescriere;

    @Column(name = "Poza_url")
    private String playlistPozaUrl;

    @Transient
    private int durataTotalaSecunde;

    public int getDurataTotalaSecunde() {
        return durataTotalaSecunde;
    }

    public void setDurataTotalaSecunde(int durataTotalaSecunde) {
        this.durataTotalaSecunde = durataTotalaSecunde;
    }

    public Long getPlaylistId() {
        return playlistId;
    }

    public void setPlaylistId(Long playlistId) {
        this.playlistId = playlistId;
    }

    public String getPlaylistNume() {
        return playlistNume;
    }

    public void setPlaylistNume(String playlistNume) {
        this.playlistNume = playlistNume;
    }

    public int getPlaylistNrascultari() {
        return playlistNrascultari;
    }

    public void setPlaylistNrascultari(int playlistNrascultari) {
        this.playlistNrascultari = playlistNrascultari;
    }

    public Long getPlaylistUserId() {
        return playlistUserId;
    }

    public void setPlaylistUserId(Long playlistUserId) {
        this.playlistUserId = playlistUserId;
    }

    public LocalDateTime getPlaylistDataCrearii() {
        return playlistDataCrearii;
    }

    public void setPlaylistDataCrearii(LocalDateTime playlistDataCrearii) {
        this.playlistDataCrearii = playlistDataCrearii;
    }

    public String getPlaylistDescriere() {
        return playlistDescriere;
    }

    public void setPlaylistDescriere(String playlistDescriere) {
        this.playlistDescriere = playlistDescriere;
    }

    public String getPlaylistPozaUrl() {
        return playlistPozaUrl;
    }

    public void setPlaylistPozaUrl(String playlistPozaUrl) {
        this.playlistPozaUrl = playlistPozaUrl;
    }

    public String getDurataInOre() {
        int minute =  durataTotalaSecunde/60;
        int seconde =  durataTotalaSecunde%60;
        int ore = minute/60;
        int minuteFinal = minute%60;

        String durata;
        if(durataTotalaSecunde == 0)
            durata = "";
        else if(ore != 0)
            durata = String.valueOf(ore) + ":" + String.valueOf(minuteFinal) + ":" + String.valueOf(seconde);
        else
            durata = String.valueOf(minute) + ":" + String.valueOf(seconde);
        return durata;
    }
}
