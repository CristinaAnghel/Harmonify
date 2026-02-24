/**
 * Clasa de serviciu care contine logica de gestionare a albumelor
 * Se ocupa de validarea datelor si apelarea repository-ului
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.service;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.Album;
import com.example.harmonify.model.Artist;
import com.example.harmonify.model.Melodii;
import com.example.harmonify.repository.AlbumRepository;
import com.example.harmonify.repository.ArtistRepository;
import com.example.harmonify.repository.MelodiiRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class AlbumService {

    private AlbumRepository albumRepository;
    private ArtistRepository artistRepository;
    private MelodiiRepository melodiiRepository;

    public AlbumService(AlbumRepository albumRepository, ArtistRepository artistRepository,  MelodiiRepository melodiiRepository) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
        this.melodiiRepository = melodiiRepository;
    }

    public List<Album> getAllAlbums(Long artistId, Long userId) {
        return albumRepository.findByArtist_ArtistIDAndAlbumUserId(artistId, userId);
    }

    public Album createAlbum(Map<String, String> albumData, Long userId) {
        Map<String,String> errors = new HashMap<>();

        String albumNume = albumData.get("albumNume");
        String dataString = albumData.get("albumDataLansare");
        String numeArtist = albumData.get("numeArtist");

        if (albumNume == null || albumNume.trim().isEmpty()) {
            errors.put("albumNume", "Numele albumului trebuie completat!");
        }else if(albumNume.length() > 25){
            errors.put("albumNume", "Numele albumului trebuie sa aiba max 25 caractere!");
        }

        LocalDate dataLansare = null;
        if (dataString == null || dataString.isEmpty()) {
            errors.put("albumDate", "Data de lansare trebuie selectata!");
        } else {
            try {
                dataLansare = LocalDate.parse(dataString);
            } catch (Exception e) {
                errors.put("albumDate", "Formatul datei este invalid!");
            }
        }

        Artist artistGasit = null;
        if (numeArtist == null || numeArtist.trim().isEmpty()) {
            errors.put("albumArtist", "Numele artistului trebuie completat!");
        } else {
            Optional<Artist> artistOpt = artistRepository.findByArtistNumeAndArtistUserID(numeArtist, userId);

            if (artistOpt.isPresent()) {
                artistGasit = artistOpt.get();
            } else {
                errors.put("albumArtist", "Artistul nu exista în biblioteca ta! Adauga-l intai la 'Artists'.");
            }
        }


        if(albumNume != null && artistGasit != null) {
            List<Album> albumArtist = artistGasit.getAlbume();

            for(Album album : albumArtist) {
                if(album.getAlbumNume().equalsIgnoreCase(albumNume)) {
                    errors.put("albumNume", "Ai deja un album cu acest nume de la acest artist!");
                    break;
                }
            }
        }


        if (!errors.isEmpty()) {
            throw new ValidationUserException(errors);
        }

        Album albumNou = new Album();
        albumNou.setAlbumNume(albumNume);
        albumNou.setAlbumDataLansare(dataLansare);
        albumNou.setArtist(artistGasit);
        albumNou.setAlbumUserId(userId);

        return albumRepository.save(albumNou);
    }

    public List<Album> getAllAlbumsByUser(Long userId) {
        return albumRepository.findByAlbumUserId(userId);
    }


    @Transactional
    public void deleteAlbum(Long albumId, Long userId) {
        Album album = albumRepository.findById(albumId.intValue())
                .orElseThrow(() -> new RuntimeException("Albumul nu a fost gasit!"));

        if (!album.getAlbumUserId().equals(userId)) {
            throw new RuntimeException("Nu ai permisiunea să stergi acest album.");
        }


        List<Melodii> melodiiInAlbum = melodiiRepository.findAllByMelodieAlbumId(albumId);

        for (Melodii melodie : melodiiInAlbum) {
            melodie.setMelodieAlbumId(null);
        }

        melodiiRepository.saveAll(melodiiInAlbum);

        albumRepository.delete(album);
    }


    public List<Album> getAlbumsBySong(Long melodieId, Long userId) {
        return albumRepository.findAlbumWithSongAndUser(melodieId, userId);
    }


    public List<Album> mostListenedAlbum(Long userId){
        List<Album> albumsUser = albumRepository.findByAlbumUserId(userId);
        Map<String,String> errors = new HashMap<>();

        if (albumsUser.isEmpty()) {
            errors.put("wrappedError", "Nu ai niciun album adaugat!");
            throw new ValidationUserException(errors);
        }


        for (Album album : albumsUser) {
            int ascultari = 0;
            List<Melodii> melodiiInAlbum = melodiiRepository.findAllByMelodieAlbumId(album.getAlbumId());
            for(Melodii melodii : melodiiInAlbum){
                ascultari+=melodii.getMelodieNrAscultari();
            }

            album.setNrAscultari(ascultari);
        }

        int ascultariMax = albumsUser.get(0).getNrAscultari();
        for (Album album : albumsUser) {
            if(album.getNrAscultari()>ascultariMax){
                ascultariMax = album.getNrAscultari();
            }
        }

        if(ascultariMax == 0){
            errors.put("wrappedError", "Nu ai ascultat niciun album!");
            throw new ValidationUserException(errors);
        }

        List<Album> albumMax = new ArrayList<>();
        for (Album album : albumsUser) {
            if(album.getNrAscultari() == ascultariMax){
                albumMax.add(album);
            }
        }

        return albumMax;
    }


    public Album updateAlbum(Long albumId, Map<String, String> albumData, Long userId) {
        Map<String,String> errors = new HashMap<>();

        Album albumExistent = albumRepository.findById(Math.toIntExact(albumId))
                .orElseThrow(() -> new RuntimeException("Albumul nu exista!"));

        if(!albumExistent.getAlbumUserId().equals(userId)){
            throw new RuntimeException("Nu ai dreptul sa modifici acest album!");
        }

        String albumNume = albumData.get("albumNume");
        String albumDataLansare = albumData.get("albumDataLansare");

        if(albumNume == null || albumNume.trim().isEmpty()){
            errors.put("albumNume", "Numele albumului trebuie completat!");
        }else if(albumNume.length() > 25){
            errors.put("albumNume", "Numele albumului trebuie sa aiba max 25 caractere!");
        }
        else{
            Artist artist = albumExistent.getArtist();
            List<Album> albumeArtist = artist.getAlbume();

            for(Album album : albumeArtist){
                if(album.getAlbumNume().equalsIgnoreCase(albumNume) && !album.getAlbumId().equals(albumId)){
                    errors.put("albumNume", "Ai deja un album cu acest nume la acest artist!");
                    break;
                }
            }

            albumExistent.setAlbumNume(albumNume);
        }


        LocalDate dataLansare = null;
        if (albumDataLansare == null || albumDataLansare.isEmpty()) {
            errors.put("albumDate", "Data de lansare trebuie selectata!");
        } else {
            try {
                dataLansare = LocalDate.parse(albumDataLansare);
            } catch (Exception e) {
                errors.put("albumDate", "Formatul datei este invalid!");
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationUserException(errors);
        }

        albumExistent.setAlbumDataLansare(dataLansare);

        return albumRepository.save(albumExistent);
    }
}
