/**
 * Controler REST care expune endpoint-uri pentru gestionarea playlisturilor
 * Include metode pentru adaugare, modificare, stergere, sortare și cautare
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.controller;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.Artist;
import com.example.harmonify.model.Melodii;
import com.example.harmonify.model.Playlist;
import com.example.harmonify.service.PlaylistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;

    @Autowired
    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    @GetMapping("/playlistWithSong/{melodieId}")
    public List<Playlist> getPlaylistsWithSong(@PathVariable Long melodieId, @RequestParam Long userId) {
        return playlistService.getAllPlaylistsBySong(melodieId, userId);
    }


    @GetMapping("/allUser")
    public List<Playlist> getAllUserPlaylists(@RequestParam Long userId) {
        return playlistService.getAllPlaylistsUser(userId);
    }


    @GetMapping("/longest")
    public ResponseEntity<?> getLongestPlaylist(@RequestParam Long userId) {
        try {
            List<Playlist> result = playlistService.getLongestPlaylist(userId);
            return ResponseEntity.ok(result);
        } catch (ValidationUserException e) {
            return ResponseEntity.badRequest().body(e.getErrors());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("wrappedError", "Eroare interna."));
        }
    }


    @GetMapping("/most-listened")
    public ResponseEntity<?> getMostListenedPlaylist(@RequestParam Long userId) {
        try {
            List<Playlist> result = playlistService.getMostListenedPlaylist(userId);
            return ResponseEntity.ok(result);
        }catch (ValidationUserException e) {
            return ResponseEntity.badRequest().body(e.getErrors());
        }catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("wrappedError", "Eroare interna."));
        }
    }


    @GetMapping("/most-commonSong")
    public ResponseEntity<?> getMostCommonSong(@RequestParam Long userId) {
        try {
            List<Melodii> result = playlistService.mostCommonSong(userId);
            return ResponseEntity.ok(result);
        }catch (ValidationUserException e) {
            return ResponseEntity.badRequest().body(e.getErrors());
        }catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("wrappedError", "Eroare interna."));
        }
    }


    @GetMapping("/most-commonArtist")
    public ResponseEntity<?> getMostCommonArtist(@RequestParam Long userId) {
        try {
            List<Artist> result = playlistService.mostCommonArtist(userId);
            return ResponseEntity.ok(result);
        }catch (ValidationUserException e) {
            return ResponseEntity.badRequest().body(e.getErrors());
        }catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("wrappedError", "Eroare interna: " + e.getMessage()));
        }
    }


    @PostMapping("add-playlist")
    public ResponseEntity<?> addPlaylist(@RequestBody Map<String, String> playlistData, @RequestParam Long userId) {
        try{
            Playlist savedPlaylist = playlistService.createPlaylist(playlistData, userId);
            return ResponseEntity.ok(savedPlaylist);
        }catch(ValidationUserException e){
            return ResponseEntity.badRequest().body(e.getErrors());
        }
    }


    @PutMapping("/listen/{playlistId}")
    public ResponseEntity<?> listen(@PathVariable Long playlistId, @RequestParam Long userId) {
        try{
            Playlist updatePlaylist = playlistService.ListenToPlaylist(playlistId, userId);
            return ResponseEntity.ok(updatePlaylist);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Eroare la ascultare" + e.getMessage());
        }
    }


    @PutMapping("/update/{playlistId}")
    public ResponseEntity<?> update(@PathVariable Long playlistId, @RequestBody Map<String, String> playlistData, @RequestParam Long userId) {
        try{
            Playlist updatePlaylist = playlistService.updatePlaylist(playlistId, playlistData, userId);
            return ResponseEntity.ok(updatePlaylist);
        }catch(ValidationUserException e){
            return ResponseEntity.badRequest().body(e.getErrors());
        }catch(RuntimeException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @DeleteMapping("/delete/{playlistId}")
    public ResponseEntity<?> deletePlaylist(@PathVariable Long playlistId, @RequestParam Long userId) {
        try{
            playlistService.deletePlaylist(playlistId, userId);
            return ResponseEntity.ok("Playlista eliminat");
        }catch(Exception e){
            return ResponseEntity.badRequest().body("Eroare la stergere" + e.getMessage());
        }
    }


    @DeleteMapping("/removeSong")
    public ResponseEntity<?> removeSong(@RequestParam Long playlistId, @RequestParam Long melodieId, @RequestParam Long userId) {
        try{
            playlistService.removeSongFromPlaylist(playlistId, melodieId, userId);
            return ResponseEntity.ok("Melodie eliminata!");
        }catch(Exception e){
            return ResponseEntity.badRequest().body("Eroare la stergere" + e.getMessage());
        }
    }
}
