/**
 * Controler REST care expune endpoint-uri pentru gestionarea albumelor
 * Include metode pentru adaugare, modificare, stergere, sortare și cautare
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.controller;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.Album;
import com.example.harmonify.model.Artist;
import com.example.harmonify.model.Playlist;
import com.example.harmonify.service.AlbumService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/albums")
public class AlbumController {

    private final AlbumService albumService;

    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    @GetMapping("/all")
    public List<Album> getAlbums(@RequestParam Long artistId, @RequestParam Long userId) {
        return albumService.getAllAlbums(artistId, userId);
    }


    @GetMapping("/most-listened")
    public ResponseEntity<?> getMostListenedAlbum(@RequestParam Long userId) {
        try {
            List<Album> result = albumService.mostListenedAlbum(userId);
            return ResponseEntity.ok(result);
        }catch (ValidationUserException e) {
            return ResponseEntity.badRequest().body(e.getErrors());
        }catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("wrappedError", "Eroare interna."));
        }
    }


    @PostMapping("/add-album")
    public ResponseEntity<?> save(@RequestBody Map<String, String> albumData, @RequestParam Long userId){
        try{
            Album savedAlbum = albumService.createAlbum(albumData, userId);
            return ResponseEntity.ok(savedAlbum);

        }catch(ValidationUserException e){
            return ResponseEntity.badRequest().body(e.getErrors());
        }
    }

    @GetMapping("/allAlbums")
    public List<Album> getAllAlbums(@RequestParam Long userId) {
        return albumService.getAllAlbumsByUser(userId);
    }


    @GetMapping("/albumWithSong/{melodieId}")
    public List<Album> getAlbumsWithSong(@PathVariable Long melodieId, @RequestParam Long userId) {
        return albumService.getAlbumsBySong(melodieId, userId);
    }


    @DeleteMapping("/delete/{albumId}")
    public ResponseEntity<?> deleteAlbum(@PathVariable Long albumId, @RequestParam Long userId) {
        try {
            albumService.deleteAlbum(albumId, userId);
            return ResponseEntity.ok("Albumul a fost sters, iar melodiile au fost pastrate.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Eroare la stergere: " + e.getMessage());
        }
    }


    @PutMapping("/update/{albumId}")
    public ResponseEntity<?> update(@PathVariable Long albumId, @RequestBody Map<String, String> albumData, @RequestParam Long userId) {
        try {
            Album updatedAlbum = albumService.updateAlbum(albumId, albumData, userId);
            return ResponseEntity.ok(updatedAlbum);
        } catch (ValidationUserException e) {
            return ResponseEntity.badRequest().body(e.getErrors());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
