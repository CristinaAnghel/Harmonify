/**
 * Controler REST care expune endpoint-uri pentru gestionarea artistilor
 * Include metode pentru adaugare, modificare, stergere, sortare și cautare
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.controller;


import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.Artist;
import com.example.harmonify.model.Melodii;
import com.example.harmonify.model.User;
import com.example.harmonify.service.ArtistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/artists")
public class ArtistController {

    public final ArtistService artistService;

    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    @GetMapping("/all")
    public List<Artist> findAll(@RequestParam Long userId){
        return artistService.getAllArtists(userId);
    }


    @GetMapping("/most-listened")
    public ResponseEntity<?> getMostListenedArtist(@RequestParam Long userId) {
        try {
            List<Artist> result = artistService.mostListedArtists(userId);
            return ResponseEntity.ok(result);
        }catch (ValidationUserException e) {
            return ResponseEntity.badRequest().body(e.getErrors());
        }catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("wrappedError", "Eroare interna."));
        }
    }


    @PostMapping("/add-artist")
    public ResponseEntity<?> save(@RequestBody Artist artist, @RequestParam Long userId){
        try{
            Artist savedArtist = artistService.createArtist(artist, userId);
            return ResponseEntity.ok(savedArtist);

        }catch(ValidationUserException e){
            return ResponseEntity.badRequest().body(e.getErrors());
        }
    }


    @DeleteMapping("/delete/{artistId}")
    public ResponseEntity<?> deleteArtist(@PathVariable Long artistId, @RequestParam Long userId) {
        try {
            artistService.deleteArtist(artistId, userId);
            return ResponseEntity.ok("Artist sters cu succes");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Eroare la stergere");
        }
    }


    @PutMapping("/update/{artistId}")
    public ResponseEntity<?> update(@PathVariable Long artistId, @RequestBody Map<String, String> artistData, @RequestParam Long userId) {
        try {
            Artist updatedArtist = artistService.updateArtist(artistId, artistData, userId);
            return ResponseEntity.ok(updatedArtist);
        } catch (ValidationUserException e) {
            return ResponseEntity.badRequest().body(e.getErrors());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
