/**
 * Clasa de serviciu care contine logica de gestionare a legaturilor dintre melodii si playlisturi
 * Se ocupa de validarea datelor si apelarea repository-ului
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.service;

import com.example.harmonify.exceptions.ValidationUserException;
import com.example.harmonify.model.Melodii;
import com.example.harmonify.model.MelodiiPlaylist;
import com.example.harmonify.repository.MelodiiPlaylistRepository;
import com.example.harmonify.repository.MelodiiRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class MelodiiPlaylistService {

    private MelodiiPlaylistRepository melodiiPlaylistrepository;
    private MelodiiRepository melodiiRepository;

    public MelodiiPlaylistService(MelodiiPlaylistRepository melodiiPlaylistrepository,  MelodiiRepository melodiiRepository) {
        this.melodiiPlaylistrepository = melodiiPlaylistrepository;
        this.melodiiRepository = melodiiRepository;
    }

    public List<MelodiiPlaylist> getAllMelodiiPlaylist() {
        return melodiiPlaylistrepository.findAll();
    }

    public MelodiiPlaylist createMelodiiPlaylist(String melodieNume, Long playlistId, Long userId) {
        Map<String,String> errors = new HashMap<>();

        List<MelodiiPlaylist> allSongs = melodiiPlaylistrepository.findByMpPlaylistIdAndMpUserId(playlistId, userId);

        Melodii melodieFound = null;
        if(melodieNume == null || melodieNume.trim().length() == 0){
            errors.put("melodieNume", "Numele melodiei trebuie completat!");
        }else{
            Optional<Melodii> melodiiOpt = melodiiRepository.findByMelodieNumeAndMelodieUserId(melodieNume, userId);

            if(melodiiOpt.isPresent()){
                melodieFound = melodiiOpt.get();

                for(MelodiiPlaylist melodiiPlaylist : allSongs){
                    if(melodieFound.getMelodieId().equals(melodiiPlaylist.getMpMelodieId())){
                        errors.put("melodieNume", "Melodia este deja in playlist!");
                    }
                }
            }else{
                errors.put("melodieNume", "Melodia nu exista in biblioteca ta! Adaug-o intai la 'Songs'.");
            }

        }

        if (!errors.isEmpty()) {
            throw new ValidationUserException(errors);
        }

        MelodiiPlaylist melodiiPlaylist = new MelodiiPlaylist();
        melodiiPlaylist.setMpPlaylistId(playlistId);
        melodiiPlaylist.setMpMelodieId(melodieFound.getMelodieId());
        melodiiPlaylist.setUserId(userId);
        melodiiPlaylist.setMpDataAdaugarii(LocalDateTime.now());

        return melodiiPlaylistrepository.save(melodiiPlaylist);
    }
}
