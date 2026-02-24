/**
 * Interfata Repository pentru accesul la datele din tabela 'MelodiiPlaylist'
 * Extinde JpaRepository pentru operatii CRUD standard
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.repository;

import com.example.harmonify.model.MelodiiPlaylist;
import com.example.harmonify.model.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MelodiiPlaylistRepository extends JpaRepository<MelodiiPlaylist,Long> {

    void deleteAllByMpMelodieId(Long melodieId);

    void deleteByMpMelodieIdAndMpPlaylistId(Long melodieId,  Long mpPlaylistId);

    void deleteByMpPlaylistId(Long playlistId);

    List<MelodiiPlaylist> findByMpPlaylistIdAndMpUserId(Long mpPlaylistId, Long userId);
}
