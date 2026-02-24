/**
 * Controler REST care expune endpoint-uri pentru gestionarea legaturilor dintre melodii si playlisturi
 * Include metode pentru adaugare, modificare
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.controller;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.MelodiiPlaylist;
import com.example.harmonify.service.MelodiiPlaylistService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/melodiiplaylist")
public class MelodiiPlaylistController {

    private final MelodiiPlaylistService melodiiPlaylistService;

    public MelodiiPlaylistController(MelodiiPlaylistService melodiiPlaylistService) {
        this.melodiiPlaylistService = melodiiPlaylistService;
    }

    @GetMapping
    public List<MelodiiPlaylist> findAll() {
        return melodiiPlaylistService.getAllMelodiiPlaylist();
    }

    @PostMapping("/add-song-playlist")
    public ResponseEntity<?> addSongPlaylist(@RequestParam String melodieNume, @RequestParam Long playlistId, @RequestParam Long userId) {
        try{
            MelodiiPlaylist melodiiPlaylist = melodiiPlaylistService.createMelodiiPlaylist(melodieNume, playlistId, userId);
            return ResponseEntity.ok(melodiiPlaylist);
        }catch(ValidationUserException e){
            return ResponseEntity.badRequest().body(e.getErrors());
        }
    }
}
