/**
 * Clasa de serviciu care contine logica de gestionare a playlisturilor
 * Se ocupa de validarea datelor si apelarea repository-ului
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.service;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.Artist;
import com.example.harmonify.model.Melodii;
import com.example.harmonify.model.MelodiiPlaylist;
import com.example.harmonify.model.Playlist;
import com.example.harmonify.repository.ArtistRepository;
import com.example.harmonify.repository.MelodiiPlaylistRepository;
import com.example.harmonify.repository.MelodiiRepository;
import com.example.harmonify.repository.PlaylistRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PlaylistService {

    private PlaylistRepository playlistRepository;
    private MelodiiPlaylistRepository  melodiiPlaylistRepository;
    private MelodiiRepository melodiiRepository;
    private ArtistRepository artistRepository;

    public PlaylistService(PlaylistRepository playlistRepository, MelodiiPlaylistRepository melodiiPlaylistRepository, MelodiiRepository melodiiRepository,  ArtistRepository artistRepository) {
        this.playlistRepository = playlistRepository;
        this.melodiiPlaylistRepository = melodiiPlaylistRepository;
        this.melodiiRepository = melodiiRepository;
        this.artistRepository = artistRepository;
    }

    public List<Playlist> getAllPlaylists() {
        return playlistRepository.findAll();
    }

    public Playlist save(Playlist playlist) {
        if(playlist.getPlaylistDataCrearii() == null)
            playlist.setPlaylistDataCrearii(LocalDateTime.now());
        return playlistRepository.save(playlist);
    }

    public List<Playlist> getAllPlaylistsBySong(Long melodieId, Long userId) {
        return playlistRepository.findPlaylistWithSongAndUser(melodieId, userId);
    }


    public List<Playlist> getAllPlaylistsUser(Long userId) {
        List<Playlist> userPlaylists = playlistRepository.findByPlaylistUserId(userId);

        for (Playlist p : userPlaylists) {
            int durata = melodiiRepository.calculeazaDurataTotalaPlaylist(p.getPlaylistId());
            p.setDurataTotalaSecunde(durata);
        }

        return userPlaylists;
    }


    public Playlist ListenToPlaylist(Long playlistId, Long userId) {
        Playlist playlistExistent = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlistul nu exista in biblioteca ta!"));

        if(!playlistExistent.getPlaylistUserId().equals(userId)){
            throw new RuntimeException("Nu ai dreptul da modifici acest playlist!");
        }

        int nrAscultari = playlistExistent.getPlaylistNrascultari();
        nrAscultari++;

        playlistExistent.setPlaylistNrascultari(nrAscultari);

        List<Melodii> melodiiPlaylist = melodiiRepository.findMelodiiInPlaylistByUserId(playlistId, userId);
        for (Melodii m : melodiiPlaylist) {
            int ascultari = m.getMelodieNrAscultari();
            m.setMelodieNrAscultari(++ascultari);
        }

        melodiiRepository.saveAll(melodiiPlaylist);

        return playlistRepository.save(playlistExistent);
    }


    public Playlist createPlaylist(Map<String, String> playlistData, Long userId) {
        Map<String,String> errors = new HashMap<>();

        String playlistNume = playlistData.get("playlistNume");
        String rawDescriere = playlistData.get("playlistDescriere");
        String playlistDescriere = (rawDescriere != null) ? rawDescriere : "";

        if(playlistNume == null || playlistNume.trim().length() == 0){
            errors.put("playlistNume", "Numele playlistului trebuie completat!");
        }else if(playlistNume.length() > 25){
            errors.put("playlistNume", "Numele playlistului trebuie sa aiba max 25 caractere!");
        }

        if(playlistDescriere.trim().length() > 20){
            errors.put("playlistDescriere", "Descrierea playlistului trebuie sa aiba maxim 20 de caractere!");

        }

        if (!errors.isEmpty()) {
            throw new ValidationUserException(errors);
        }

        Playlist playlistNou = new Playlist();
        playlistNou.setPlaylistNume(playlistNume);
        playlistNou.setPlaylistDescriere(playlistDescriere);
        playlistNou.setPlaylistDataCrearii(LocalDateTime.now());
        playlistNou.setPlaylistUserId(userId);
        playlistNou.setPlaylistNrascultari(0);

        return playlistRepository.save(playlistNou);
    }


    public Playlist updatePlaylist(Long playlistId, Map<String, String> playlistData, Long userId) {
        Map<String,String> errors = new HashMap<>();

        Playlist playlistExistent = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlistul nu exista in biblioteca ta!"));

        if(!playlistExistent.getPlaylistUserId().equals(userId)){
            throw new RuntimeException("Nu ai dreptul da modifici acest playlist!");
        }


        String playlistNume = playlistData.get("playlistNume");
        String playlistDescriere = playlistData.get("playlistDescriere");

        if(playlistNume == null || playlistNume.trim().length() == 0){
            errors.put("playlistNume", "Numele playlistului trebuie completat!");
        }else if(playlistNume.length() > 25){
            errors.put("playlistNume", "Numele playlistului trebuie sa aiba max 25 caractere!");
        }
        else {
            playlistExistent.setPlaylistNume(playlistNume);
        }

        if (playlistDescriere != null) {
            if (playlistDescriere.length() > 20) {
                errors.put("playlistDescriere", "Descrierea playlistului trebuie să aibă maxim 20 de caractere!");
            } else {
                playlistExistent.setPlaylistDescriere(playlistDescriere);
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationUserException(errors);
        }

        return playlistRepository.save(playlistExistent);
    }


    @Transactional
    public void deletePlaylist(Long playlistId, Long userId) {
        Playlist playlistDelete = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlistul nu exista in biblioteca ta!"));

        if(!playlistDelete.getPlaylistUserId().equals(userId)){
            throw new RuntimeException("Nu ai dreptul sa stergi acest playlist!");
        }

        melodiiPlaylistRepository.deleteByMpPlaylistId(playlistId);

        playlistRepository.delete(playlistDelete);
    }


    @Transactional
    public void removeSongFromPlaylist(Long playlistId, Long melodieId, Long userId) {
        Playlist playlistDelete = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlistul nu exista in biblioteca ta!"));

        if(!playlistDelete.getPlaylistUserId().equals(userId)){
            throw new RuntimeException("Nu ai dreptul sa stergi acest playlist!");
        }

        melodiiPlaylistRepository.deleteByMpMelodieIdAndMpPlaylistId(melodieId, playlistId);
    }


    public List<Playlist> getLongestPlaylist(Long userId) {
        List<Playlist> playlistsUser = playlistRepository.findByPlaylistUserId(userId);
        Map<String,String> errors = new HashMap<>();

        if (playlistsUser.isEmpty()) {
            errors.put("wrappedError", "Nu ai creat niciun playlist inca!");
            throw new ValidationUserException(errors);
        }

        for (Playlist p : playlistsUser) {
            int durata = melodiiRepository.calculeazaDurataTotalaPlaylist(p.getPlaylistId());
            p.setDurataTotalaSecunde(durata);
        }

        int durataMax = playlistsUser.get(0).getDurataTotalaSecunde();
        for(Playlist playlist : playlistsUser){
            if(playlist.getDurataTotalaSecunde()>durataMax){
                durataMax = playlist.getDurataTotalaSecunde();
            }
        }

        if (durataMax == 0) {
            errors.put("wrappedError", "Playlist-urile tale nu contin melodii!");
            throw new ValidationUserException(errors);
        }


        List<Playlist> playlistsMax = new ArrayList<>();
        for(Playlist playlist : playlistsUser){
            if(playlist.getDurataTotalaSecunde() ==  durataMax){
                playlistsMax.add(playlist);
            }
        }

        return playlistsMax;
    }


    public List<Playlist> getMostListenedPlaylist(Long userId) {
        List<Playlist> playlistsUser = playlistRepository.findByPlaylistUserId(userId);
        Map<String,String> errors = new HashMap<>();

        if (playlistsUser.isEmpty()) {
            errors.put("wrappedError", "Nu ai creat niciun playlist inca!");
            throw new ValidationUserException(errors);
        }

        int ascultariMax = playlistsUser.get(0).getPlaylistNrascultari();
        for(Playlist playlist : playlistsUser){
            if(playlist.getPlaylistNrascultari()>ascultariMax){
                ascultariMax = playlist.getPlaylistNrascultari();
            }
        }

        if(ascultariMax == 0){
            errors.put("wrappedError", "Nu ai ascultat niciun playlist!");
            throw new ValidationUserException(errors);
        }

        List<Playlist> playlistsMax = new ArrayList<>();
        for(Playlist playlist : playlistsUser){
            if(playlist.getPlaylistNrascultari() == ascultariMax){
                playlistsMax.add(playlist);
            }
        }

        return playlistsMax;

    }


    public List<Melodii> mostCommonSong(Long userId) {
        List<Playlist> playlistsUser = playlistRepository.findByPlaylistUserId(userId);
        Map<String,String> errors = new HashMap<>();

        if (playlistsUser.isEmpty()) {
            errors.put("wrappedError", "Nu ai creat niciun playlist inca!");
            throw new ValidationUserException(errors);
        }

        Map<Melodii, Integer> melodiiAparitii = new HashMap<>();

        for(Playlist playlist : playlistsUser){
            List<MelodiiPlaylist> melodiiInPlaylist =  melodiiPlaylistRepository.findByMpPlaylistIdAndMpUserId(playlist.getPlaylistId(), userId);
            for(MelodiiPlaylist melodiiPlaylist : melodiiInPlaylist){
                Melodii melodie = melodiiRepository.findById(melodiiPlaylist.getMpMelodieId()).get();

                if(melodiiAparitii.containsKey(melodie)){
                    int aparitii = melodiiAparitii.get(melodie);
                    aparitii++;
                    melodiiAparitii.put(melodie,aparitii);
                }else{
                    melodiiAparitii.put(melodie, 1);
                }
            }
        }


        int aparitiiMax = -1;
        for(Map.Entry<Melodii, Integer> entry : melodiiAparitii.entrySet()){
            if(entry.getValue()>aparitiiMax){
                aparitiiMax = entry.getValue();
            }
        }

        if(aparitiiMax == 0){
            errors.put("wrappedError", "Nu ai adaugat nicio melodie in playlisturi!");
            throw new ValidationUserException(errors);
        }

        List<Melodii> melodiiMax = new ArrayList<>();
        for(Map.Entry<Melodii, Integer> entry : melodiiAparitii.entrySet()){
            if(entry.getValue() == aparitiiMax){
                melodiiMax.add(entry.getKey());
            }
        }

        return melodiiMax;
    }


    @Transactional
    public List<Artist> mostCommonArtist(Long userId) {
        List<Playlist> playlistsUser = playlistRepository.findByPlaylistUserId(userId);
        Map<String,String> errors = new HashMap<>();

        if (playlistsUser.isEmpty()) {
            errors.put("wrappedError", "Nu ai creat niciun playlist inca!");
            throw new ValidationUserException(errors);
        }

        Map<Long, Integer> artistAparitii = new HashMap<>();

        for(Playlist playlist : playlistsUser){
            List<MelodiiPlaylist> melodiiInPlaylist = melodiiPlaylistRepository.findByMpPlaylistIdAndMpUserId(playlist.getPlaylistId(), userId);

            for(MelodiiPlaylist mp : melodiiInPlaylist){
                Melodii melodie = melodiiRepository.findById(mp.getMpMelodieId()).orElse(null);

                if(melodie != null && melodie.getArtist() != null) {
                    Long artistId = melodie.getArtist().getArtistID();

                    if(artistAparitii.containsKey(artistId)){
                        int aparitii = artistAparitii.get(artistId);
                        aparitii++;
                        artistAparitii.put(artistId,aparitii);
                    }else{
                        artistAparitii.put(artistId, 1);
                    }
                }
            }
        }

        if(artistAparitii.isEmpty()){
            errors.put("wrappedError", "Nu s-au putut calcula artistii");
            throw new ValidationUserException(errors);
        }

        int aparitiiMax = 0;
        for(int count : artistAparitii.values()){
            if(count > aparitiiMax){
                aparitiiMax = count;
            }
        }


        List<Artist> artistMax = new ArrayList<>();
        for(Map.Entry<Long, Integer> entry : artistAparitii.entrySet()){
            if(entry.getValue() == aparitiiMax){
                artistMax.add(artistRepository.findById(entry.getKey()).orElse(null));
            }
        }

        return artistMax;
    }
}
