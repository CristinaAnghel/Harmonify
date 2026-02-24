/**
 * Entitate JPA care mapeaza tabela 'Melodii' din baza de date
 * Defineste atributele melodiei si relatiile cu artistii si albumele
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "[Melodii]")
public class Melodii {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long melodieId;

    @Column(name = "Nume")
    private String melodieNume;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ArtistID", nullable = false)
    @JsonIgnore
    private Artist artist;

    @Column(name = "AlbumID")
    private Long melodieAlbumId;

    @Column(name = "Gen")
    private String melodieGen;

    @Column(name = "Durata")
    private int melodieDurata;

    @Column(name = "Nr_ascultari")
    private int melodieNrAscultari;

    @Column(name = "Url_fisier")
    private String melodieUrl;

    @Column(name = "UserID")
    private Long melodieUserId;

    @ManyToOne
    @JoinColumn(name = "AlbumID", insertable = false, updatable = false)
    @JsonIgnore
    private Album albumInfo;

    public Album getAlbumInfo() {
        return albumInfo;
    }

    public void setAlbumInfo(Album albumInfo) {
        this.albumInfo = albumInfo;
    }

    public Long getMelodieUserId() {
        return melodieUserId;
    }

    public void setMelodieUserId(Long melodieUserId) {
        this.melodieUserId = melodieUserId;
    }

    public Long getMelodieId() {
        return melodieId;
    }

    public void setMelodieId(Long melodieId) {
        this.melodieId = melodieId;
    }

    public String getMelodieNume() {
        return melodieNume;
    }

    public void setMelodieNume(String melodieNume) {
        this.melodieNume = melodieNume;
    }

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    public Long getMelodieAlbumId() {
        return melodieAlbumId;
    }

    public void setMelodieAlbumId(Long melodieAlbumId) {
        this.melodieAlbumId = melodieAlbumId;
    }

    public String getMelodieGen() {
        return melodieGen;
    }

    public void setMelodieGen(String melodieGen) {
        this.melodieGen = melodieGen;
    }

    public int getMelodieDurata() {
        return melodieDurata;
    }

    public void setMelodieDurata(int melodieDurata) {
        this.melodieDurata = melodieDurata;
    }

    public int getMelodieNrAscultari() {
        return melodieNrAscultari;
    }

    public void setMelodieNrAscultari(int melodieNrAscultari) {
        this.melodieNrAscultari = melodieNrAscultari;
    }

    public String getMelodieUrl() {
        return melodieUrl;
    }

    public void setMelodieUrl(String melodieUrl) {
        this.melodieUrl = melodieUrl;
    }

    public String getNumeArtist(){
        return artist != null ? artist.getArtistNume() : "Artist necunoscut";
    }

    public String getDurataInMinute(){
        int minute =  melodieDurata/60;
        int seconde =  melodieDurata%60;
        String durata = String.valueOf(minute) + ":" + String.valueOf(seconde);
        return durata;
    }

    public String getNumeAlbum() {
        return albumInfo != null ? albumInfo.getAlbumNume() : "";
    }
}
