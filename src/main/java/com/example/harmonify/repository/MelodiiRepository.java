/**
 * Interfata Repository pentru accesul la datele din tabela 'Melodii'
 * Extinde JpaRepository pentru operatii CRUD standard
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.repository;

import com.example.harmonify.model.Melodii;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MelodiiRepository extends JpaRepository<Melodii, Long> {

    List<Melodii> findByArtist_ArtistIDAndMelodieUserId(Long artistId, Long userId);

    void deleteAllByArtist_ArtistID(Long artistId);

    List<Melodii> findByMelodieAlbumIdAndMelodieUserId(Long albumId, Long userId);

    List<Melodii> findAllByMelodieAlbumId(Long albumId);

    List<Melodii> findByMelodieUserId(Long userId);

    @Query("SELECT m FROM Melodii m WHERE m.melodieUserId = :userId AND m.melodieId IN" +
            "(SELECT mp.mpMelodieId FROM MelodiiPlaylist  mp WHERE mp.mpPlaylistId = :playlistId)")
    List<Melodii> findMelodiiInPlaylistByUserId(@Param("playlistId") Long playlistId, @Param("userId") Long userId);


    @Query("SELECT COALESCE(SUM(m.melodieDurata), 0) FROM Melodii m " +
            "WHERE m.melodieId IN " +
            "(SELECT mp.mpMelodieId FROM MelodiiPlaylist mp WHERE mp.mpPlaylistId = :playlistId)")
    int calculeazaDurataTotalaPlaylist(@Param("playlistId") Long playlistId);

    Optional<Melodii> findByMelodieNumeAndMelodieUserId(String melodieNume, Long userId);
}
