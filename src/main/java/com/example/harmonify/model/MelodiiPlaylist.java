/**
 * Entitate JPA care mapeaza tabela 'MelodiiPlaylist' din baza de date
 * Defineste atributele si relatiile dintre melodii si playlisturi
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "MelodiiPlaylist", schema = "dbo")
public class MelodiiPlaylist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MelodiiPlaylistID")
    private Long mpId;

    @Column(name = "MelodieID")
    @JsonProperty("mpMelodieId")
    private Long mpMelodieId;

    @Column(name = "PlaylistID")
    @JsonProperty("mpPlaylistId")
    private Long mpPlaylistId;

    @Column(name = "Pozitie")
    private int mpPozitie;

    @Column(name = "Data_adaugarii")
    private LocalDateTime mpDataAdaugarii;

    @Column(name = "UserID")
    private Long mpUserId;

    public Long getUserId() {
        return mpUserId;
    }

    public void setUserId(Long userId) {
        this.mpUserId = userId;
    }

    public Long getMpId() {
        return mpId;
    }

    public void setMpId(Long mpId) {
        this.mpId = mpId;
    }

    public Long getMpMelodieId() {
        return mpMelodieId;
    }

    public void setMpMelodieId(Long mpMelodieId) {
        this.mpMelodieId = mpMelodieId;
    }

    public Long getMpPlaylistId() {
        return mpPlaylistId;
    }

    public void setMpPlaylistId(Long mpPlaylistId) {
        this.mpPlaylistId = mpPlaylistId;
    }

    public int getMpPozitie() {
        return mpPozitie;
    }

    public void setMpPozitie(int mpPozitie) {
        this.mpPozitie = mpPozitie;
    }

    public LocalDateTime getMpDataAdaugarii() {
        return mpDataAdaugarii;
    }

    public void setMpDataAdaugarii(LocalDateTime mpDataAdaugarii) {
        this.mpDataAdaugarii = mpDataAdaugarii;
    }

}
