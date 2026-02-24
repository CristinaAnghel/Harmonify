/**
 * Interfata Repository pentru accesul la datele din tabela 'Playlist'
 * Extinde JpaRepository pentru operatii CRUD standard
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.repository;

import com.example.harmonify.model.Melodii;
import com.example.harmonify.model.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    @Query("SELECT p FROM Playlist p WHERE p.playlistUserId = :userId AND p.playlistId IN " +
            "(SELECT mp.mpPlaylistId FROM MelodiiPlaylist mp WHERE mp.mpMelodieId = :melodieId)")
    List<Playlist> findPlaylistWithSongAndUser(@Param("melodieId") Long melodieId, @Param("userId") Long userId);


    List<Playlist> findByPlaylistUserId(Long userId);
}
