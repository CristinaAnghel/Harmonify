/**
 * Clasa de serviciu care contine logica de gestionare a artistilor
 * Se ocupa de validarea datelor si apelarea repository-ului
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.service;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.Album;
import com.example.harmonify.model.Artist;
import com.example.harmonify.model.Melodii;
import com.example.harmonify.model.User;
import com.example.harmonify.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ArtistService {

    private ArtistRepository artistRepository;
    private final UserRepository userRepository;
    private final MelodiiRepository melodiiRepository;
    private final AlbumRepository albumRepository;
    private final MelodiiPlaylistRepository melodiiPlaylistRepository;

    public ArtistService(ArtistRepository artistRepository, UserRepository userRepository, MelodiiRepository melodiiRepository, AlbumRepository albumRepository,  MelodiiPlaylistRepository melodiiPlaylistRepository) {
        this.artistRepository=artistRepository;
        this.userRepository=userRepository;
        this.melodiiRepository = melodiiRepository;
        this.albumRepository = albumRepository;
        this.melodiiPlaylistRepository = melodiiPlaylistRepository;
    }

    public List<Artist> getAllArtists(Long userId) {
        return artistRepository.findByArtistUserID(userId);
    }

    public Artist createArtist(Artist artist, Long userId) {
        Map<String,String> errors = new HashMap<>();

        if(artist.getArtistNume() == null || artist.getArtistNume().trim().isEmpty()){
            errors.put("artistNume", "Numele artistului trebuie completat!");
        }else if(artist.getArtistNume().length() >= 25){
            errors.put("artistNume", "Numele artistului trebuie sa aiba max. 25 caractere!");
        }
        else{
            Optional<Artist> artistCuAcelasiNumeOpt = artistRepository.findByArtistNumeAndArtistUserID(artist.getArtistNume(), userId);

            if (artistCuAcelasiNumeOpt.isPresent()){
                errors.put("artistNume", "Artistul exista deja in biblioteca ta!");
            }
        }


        if (!errors.isEmpty()) {
            throw new ValidationUserException(errors);
        }

        artist.setArtistUserID(userId);

        return artistRepository.save(artist);
    }


    @Transactional
    public void deleteArtist(Long artistId, Long userId) {
        Artist artist = artistRepository.findByArtistIDAndArtistUserID(artistId, userId)
                .orElseThrow(() -> new RuntimeException("Artistul nu a fost gasit sau nu iti apartine."));

        List<Melodii> melodiiArtist = artist.getMelodii();
        if (melodiiArtist != null && !melodiiArtist.isEmpty()) {
            for (Melodii melodie : melodiiArtist) {
                melodiiPlaylistRepository.deleteAllByMpMelodieId(melodie.getMelodieId());
            }

            melodiiRepository.deleteAll(melodiiArtist);
        }

        List<Album> albumeArtist = artist.getAlbume();
        if (albumeArtist != null && !albumeArtist.isEmpty()) {
            albumRepository.deleteAll(albumeArtist);
        }


        artistRepository.delete(artist);
    }

    public List<Artist> mostListedArtists(Long userId) {
        List<Artist> artistsUser = artistRepository.findByArtistUserID(userId);
        Map<String,String> errors = new HashMap<>();

        if (artistsUser.isEmpty()) {
            errors.put("wrappedError", "Nu ai niciun artist adaugat!");
            throw new ValidationUserException(errors);
        }

        for(Artist artist : artistsUser) {
            int ascultari = 0;
            List<Melodii> melodiiArtist = artist.getMelodii();
            for(Melodii melodii : melodiiArtist) {
                ascultari += melodii.getMelodieNrAscultari();
            }

            artist.setNrAscultari(ascultari);
        }

        int ascultariMax = artistsUser.get(0).getNrAscultari();
        for(Artist artist : artistsUser) {
            if(artist.getNrAscultari() > ascultariMax) {
                ascultariMax = artist.getNrAscultari();
            }
        }

        if(ascultariMax == 0){
            errors.put("wrappedError", "Nu ai ascultat niciun artist!");
            throw new ValidationUserException(errors);
        }

        List<Artist> artistMax = new ArrayList<>();
        for(Artist artist : artistsUser) {
            if(artist.getNrAscultari() == ascultariMax) {
                artistMax.add(artist);
            }
        }

        return artistMax;

    }


    public Artist updateArtist(Long artistId, Map<String, String> artistData, Long userId) {
        Map<String,String> errors = new HashMap<>();

        Artist artistExistent = artistRepository.findById(artistId)
                .orElseThrow(() -> new RuntimeException("Artistul nu exista!"));

        if(!artistExistent.getArtistUserID().equals(userId)){
            throw new RuntimeException("Nu ai dreptul sa modifici acest artist!");
        }

        String artistNumeNou = artistData.get("artistNume");

        if(artistNumeNou == null || artistNumeNou.trim().isEmpty()){
            errors.put("artistNume", "Numele artistului trebuie completat!");
        }else if(artistNumeNou.length() >= 25){
            errors.put("artistNume", "Numele artistului trebuie sa aiba max 25 caractere!");
        }
        else {
            Optional<Artist> artistCuAcelasiNumeOpt = artistRepository.findByArtistNumeAndArtistUserID(artistNumeNou, userId);

            if (artistCuAcelasiNumeOpt.isPresent()) {
                Artist duplicateArtist = artistCuAcelasiNumeOpt.get();

                if (!duplicateArtist.getArtistID().equals(artistId)) {
                    errors.put("artistNume", "Artistul exista deja in biblioteca ta!");
                }
            }

            if (!errors.containsKey("artistNume")) {
                artistExistent.setArtistNume(artistNumeNou);
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationUserException(errors);
        }

        return artistRepository.save(artistExistent);
    }
}
