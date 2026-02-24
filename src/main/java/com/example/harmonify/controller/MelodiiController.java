/**
 * Controler REST care expune endpoint-uri pentru gestionarea melodiilor
 * Include metode pentru adaugare, modificare, stergere, sortare și cautare
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.controller;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.Album;
import com.example.harmonify.model.Melodii;
import com.example.harmonify.model.Playlist;
import com.example.harmonify.service.MelodiiService;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/melodii")
public class MelodiiController {

    private final MelodiiService melodiiService;

    public MelodiiController(MelodiiService melodiiService) {
        this.melodiiService = melodiiService;
    }

    @GetMapping("/all")
    public List<Melodii> getAll(@RequestParam Long artistId, @RequestParam Long userId) {
        return melodiiService.getAllMelodii(artistId, userId);
    }

    @GetMapping("/allInAlbum")
    public List<Melodii> getAllInAlbum(@RequestParam Long albumId, @RequestParam Long userId) {
        return melodiiService.getAllMelodiiInAlbum(albumId, userId);
    }


    @GetMapping("/allUser")
    public List<Melodii> getAllUser(@RequestParam Long userId) {
        return melodiiService.getAllMelodiiUser(userId);
    }


    @GetMapping("/melodiiInPlaylist/{playlistId}")
    public List<Melodii> getMelodiiInPlaylist(@PathVariable Long playlistId, @RequestParam Long userId) {
        return melodiiService.getAllMelodiiByPlaylist(playlistId, userId);
    }


    @GetMapping("/most-listened")
    public ResponseEntity<?> getMostListenedSong(@RequestParam Long userId) {
        try {
            List<Melodii> result = melodiiService.getMostListenedSong(userId);
            return ResponseEntity.ok(result);
        }catch (ValidationUserException e) {
            return ResponseEntity.badRequest().body(e.getErrors());
        }catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("wrappedError", "Eroare interna."));
        }
    }


    @PostMapping("add-melodie")
    public ResponseEntity<?> save(@RequestBody Map<String, String> melodieData, @RequestParam Long userId){
        try{
            Melodii savedMelodie = melodiiService.createMelodie(melodieData, userId);
            return ResponseEntity.ok(savedMelodie);

        }catch(ValidationUserException e){
            return ResponseEntity.badRequest().body(e.getErrors());
        }
    }


    @DeleteMapping("/delete/{melodieId}")
    public ResponseEntity<?> delete(@PathVariable Long melodieId, @RequestParam Long userId){
        try{
            melodiiService.deleteMelodie(melodieId, userId);
            return ResponseEntity.ok("Melodia a fost stearsa!");
        }catch(Exception e){
            return ResponseEntity.badRequest().body("Eroare la stergere" + e.getMessage());
        }
    }


    @PutMapping("/update/{melodieId}")
    public ResponseEntity<?> update(@PathVariable Long melodieId, @RequestBody Map<String, String> melodieData, @RequestParam Long userId) {
        try {
            Melodii updatedMelodie = melodiiService.updateMelodie(melodieId, melodieData, userId);
            return ResponseEntity.ok(updatedMelodie);
        } catch (ValidationUserException e) {
            return ResponseEntity.badRequest().body(e.getErrors());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PutMapping("/listen/{melodieId}")
    public ResponseEntity<?> listen(@PathVariable Long melodieId, @RequestParam Long userId) {
        try{
            Melodii updatedMelodie = melodiiService.ListenToSong(melodieId, userId);
            return ResponseEntity.ok(updatedMelodie);
        }catch(Exception e){
            return ResponseEntity.badRequest().body("Eroare la ascultare" + e.getMessage());
        }
    }
}
