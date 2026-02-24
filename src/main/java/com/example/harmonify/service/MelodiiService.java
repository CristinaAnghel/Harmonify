/**
 * Clasa de serviciu care contine logica de gestionare a melodiilor
 * Se ocupa de validarea datelor si apelarea repository-ului
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.service;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.*;
import com.example.harmonify.repository.AlbumRepository;
import com.example.harmonify.repository.ArtistRepository;
import com.example.harmonify.repository.MelodiiPlaylistRepository;
import com.example.harmonify.repository.MelodiiRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MelodiiService {

    private MelodiiRepository melodiiRepository;
    private ArtistRepository artistRepository;
    private AlbumRepository albumRepository;
    private MelodiiPlaylistRepository melodiiPlaylistRepository;

    public MelodiiService(MelodiiRepository melodiiRepository, ArtistRepository artistRepository, AlbumRepository albumRepository, MelodiiPlaylistRepository melodiiPlaylistRepository) {
        this.melodiiRepository = melodiiRepository;
        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
        this.melodiiPlaylistRepository = melodiiPlaylistRepository;
    }

    public List<Melodii> getAllMelodii(Long artistId, Long userId) {
        return melodiiRepository.findByArtist_ArtistIDAndMelodieUserId(artistId, userId);
    }


    public List<Melodii> getAllMelodiiInAlbum(Long albumId, Long userId) {
        return melodiiRepository.findByMelodieAlbumIdAndMelodieUserId(albumId, userId);
    }


    public Melodii createMelodie(Map<String, String> melodieData, Long userId) {
        Map<String,String> errors = new HashMap<>();

        String melodieNume = melodieData.get("melodieNume");
        String melodieArtist = melodieData.get("melodieArtist");
        String melodieAlbum = melodieData.get("melodieAlbum");
        String melodieGen =  melodieData.get("melodieGen");
        String melodieDurata = melodieData.get("melodieDurata");

        if(melodieNume == null || melodieNume.trim().length() == 0){
            errors.put("melodieNume", "Numele melodiei trebuie completat!");
        }else if(melodieNume.length() > 25)
        {
            errors.put("melodieNume", "Numele melodie trebuie sa aiba max 25 caractere!");
        }

        if(melodieGen == null || melodieGen.trim().length() == 0){
            errors.put("melodieGen", "Genul melodiei trebuie completat!");
        }else if(melodieGen.length() > 25){
            errors.put("melodieGen", "Genul melodie trebuie sa aiba max 25 caractere!");
        }

        Artist artistFound = null;
        if (melodieArtist == null || melodieArtist.trim().isEmpty()) {
            errors.put("melodieArtist", "Numele artistului trebuie completat!");
        } else {
            Optional<Artist> artistOpt = artistRepository.findByArtistNumeAndArtistUserID(melodieArtist, userId);

            if (artistOpt.isPresent()) {
                artistFound = artistOpt.get();
            } else {
                errors.put("melodieArtist", "Artistul nu exista in biblioteca ta! Adauga-l intai la 'Artists'.");
            }
        }


        if(melodieNume != null && artistFound != null){
            List<Melodii> melodiiArtist = artistFound.getMelodii();

            for(Melodii m : melodiiArtist) {
                if(m.getMelodieNume().equalsIgnoreCase(melodieNume)) {
                    errors.put("melodieNume", "Ai deja o melodie cu acest nume la acest artist!");
                    break;
                }
            }
        }


        Album albumFound = null;
        if(melodieAlbum != null && !melodieAlbum.trim().isEmpty()) {
            Optional<Album> albumOpt = albumRepository.findByAlbumNumeAndAlbumUserId(melodieAlbum, userId);

            if(albumOpt.isPresent()) {
                albumFound = albumOpt.get();

                if (artistFound != null) {
                    if (!albumFound.getArtist().getArtistID().equals(artistFound.getArtistID())) {
                        errors.put("melodieAlbum", "Albumul '" + albumFound.getAlbumNume() +
                                "' nu aparține artistului '" + artistFound.getArtistNume() + "'!");
                    }
                }
            }else{
                errors.put("melodieAlbum", "Albumul nu exista in biblioteca ta! Adauga-l intai la 'Albums'.");
            }
        }


        int durataSecunde = 0;
        if (melodieDurata == null || melodieDurata.trim().isEmpty()) {
            errors.put("melodieDurata", "Durata melodiei trebuie completata!");
        } else {
            try {
                durataSecunde = Integer.parseInt(melodieDurata);

                if (durataSecunde <= 0) {
                    errors.put("melodieDurata", "Durata trebuie să fie un numar pozitiv!");
                }
            } catch (NumberFormatException e) {
                errors.put("melodieDurata", "Durata trebuie să fie un numar valid!");
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationUserException(errors);
        }

        Melodii melodieNoua =  new Melodii();
        melodieNoua.setMelodieDurata(durataSecunde);
        melodieNoua.setMelodieNume(melodieNume);
        melodieNoua.setMelodieGen(melodieGen);
        if (albumFound != null) {
            melodieNoua.setMelodieAlbumId(albumFound.getAlbumId());
        } else {
            melodieNoua.setMelodieAlbumId(null);
        }
        melodieNoua.setArtist(artistFound);
        melodieNoua.setMelodieUserId(userId);

        return melodiiRepository.save(melodieNoua);
    }


    public List<Melodii> getAllMelodiiUser(Long userId) {
        return melodiiRepository.findByMelodieUserId(userId);
    }

    @Transactional
    public void deleteMelodie(Long melodieId, Long userId) {
        Melodii melodieDelete = melodiiRepository.findById(melodieId).
                orElseThrow(() -> new RuntimeException("Melodii nu exista in biblioteca ta!"));

        if(!melodieDelete.getMelodieUserId().equals(userId)) {
            throw new RuntimeException("Nu ai permisiune ca sa stergi aceasta melodie!");
        }

        melodiiPlaylistRepository.deleteById(melodieId);

        melodiiRepository.delete(melodieDelete);
    }


    @Transactional
    public Melodii updateMelodie(Long melodieId, Map<String, String> melodieData, Long userId) {
        Map<String, String> errors = new HashMap<>();

        Melodii melodieExistenta = melodiiRepository.findById(melodieId)
                .orElseThrow(() -> new RuntimeException("Melodia nu exista!"));

        if (!melodieExistenta.getMelodieUserId().equals(userId)) {
            throw new RuntimeException("Nu ai dreptul să modifici aceasta melodie!");
        }

        String melodieNume =  melodieData.get("melodieNume");
        String melodieAlbum = melodieData.get("melodieAlbum");
        String melodieGen = melodieData.get("melodieGen");
        String melodieDurata = melodieData.get("melodieDurata");

        if(melodieNume == null || melodieNume.trim().isEmpty()) {
            errors.put("melodieNume", "Numele melodiei trebuie completat!");
        }else if(melodieNume.length() > 25) {
            errors.put("melodieNume", "Numele melodiei trebuie sa aiba max 25 caractere!");
        }
        else {
            Artist artist = melodieExistenta.getArtist();
            List<Melodii> melodiiArtist = artist.getMelodii();

            for(Melodii m : melodiiArtist) {

                if(m.getMelodieNume().equalsIgnoreCase(melodieNume) && !m.getMelodieId().equals(melodieId)) {
                    errors.put("melodieNume", "Ai deja o melodie cu acest nume la acest artist!");
                    break;
                }
            }
            melodieExistenta.setMelodieNume(melodieNume);
        }

        if (melodieGen == null || melodieGen.trim().isEmpty()) {
            errors.put("melodieGen", "Genul melodiei trebuie completat!");
        } else if (melodieGen.length() > 25) {
            errors.put("melodieGen", "Genul melodie trebuie sa aiba max 25 caractere!");
        } else {
            melodieExistenta.setMelodieGen(melodieGen);
        }

        if (melodieDurata != null && !melodieDurata.trim().isEmpty()) {
            try {
                int durataSecunde = Integer.parseInt(melodieDurata);
                if (durataSecunde > 0) {
                    melodieExistenta.setMelodieDurata(durataSecunde);
                } else {
                    errors.put("melodieDurata", "Durata trebuie să fie pozitiva!");
                }
            } catch (NumberFormatException e) {
                errors.put("melodieDurata", "Durata invalida!");
            }
        }else{
            errors.put("melodieDurata", "Durata melodiei trebuie completata!");
        }

        Artist artistMelodie = melodieExistenta.getArtist();
        if (melodieAlbum != null && !melodieAlbum.trim().isEmpty()) {
            Optional<Album> albumOpt = albumRepository.findByAlbumNumeAndAlbumUserId(melodieAlbum, userId);
            if (albumOpt.isPresent()) {
                Album albumGasit = albumOpt.get();

                if (!albumGasit.getArtist().getArtistID().equals(artistMelodie.getArtistID())) {
                    errors.put("melodieAlbum", "Albumul selectat nu apartine acestui artist!");
                } else {
                    melodieExistenta.setMelodieAlbumId(albumGasit.getAlbumId());
                }
            } else {
                errors.put("melodieAlbum", "Albumul nu exista în biblioteca ta!");
            }
        } else if (melodieAlbum != null && melodieAlbum.trim().isEmpty()) {
            melodieExistenta.setMelodieAlbumId(null);
        }

        if (!errors.isEmpty()) {
            throw new ValidationUserException(errors);
        }

        return melodiiRepository.save(melodieExistenta);
    }


    public Melodii ListenToSong(Long melodieId, Long userId) {
        Melodii melodieExistenta = melodiiRepository.findById(melodieId)
                .orElseThrow(() -> new RuntimeException("Melodia nu exista!"));

        if (!melodieExistenta.getMelodieUserId().equals(userId)) {
            throw new RuntimeException("Nu ai dreptul sa modifici aceasta melodie!");
        }

        int nrAscultari = melodieExistenta.getMelodieNrAscultari();
        nrAscultari++;

        melodieExistenta.setMelodieNrAscultari(nrAscultari);

        return melodiiRepository.save(melodieExistenta);
    }


    public List<Melodii> getAllMelodiiByPlaylist(Long playlistId, Long userId) {
        return melodiiRepository.findMelodiiInPlaylistByUserId(playlistId, userId);
    }


    public List<Melodii> getMostListenedSong(Long userId) {
        List<Melodii> melodiiUser = melodiiRepository.findByMelodieUserId(userId);
        Map<String,String> errors = new HashMap<>();

        if (melodiiUser.isEmpty()) {
            errors.put("wrappedError", "Nu ai nicio melodie adaugata!");
            throw new ValidationUserException(errors);
        }


        int ascultariMax = melodiiUser.get(0).getMelodieNrAscultari();
        for (Melodii melodii : melodiiUser) {
            if(melodii.getMelodieNrAscultari() > ascultariMax){
                ascultariMax = melodii.getMelodieNrAscultari();
            }
        }

        if(ascultariMax == 0){
            errors.put("wrappedError", "Nu ai ascultat nicio melodie!");
            throw new ValidationUserException(errors);
        }

        List<Melodii> melodiiMax = new ArrayList<>();
        for (Melodii melodii : melodiiUser) {
            if(melodii.getMelodieNrAscultari() == ascultariMax){
                melodiiMax.add(melodii);
            }
        }

        return melodiiMax;
    }
}
