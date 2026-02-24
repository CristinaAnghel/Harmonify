/**
 * Interfata Repository pentru accesul la datele din tabela 'Album'
 * Extinde JpaRepository pentru operatii CRUD standard
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.repository;

import com.example.harmonify.model.Album;
import com.example.harmonify.model.Artist;
import com.example.harmonify.model.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlbumRepository extends JpaRepository<Album,Integer> {

    List<Album> findByArtist_ArtistIDAndAlbumUserId(Long artistId, Long userId);

    void deleteAllByArtist_ArtistID(Long artistId);

    List<Album> findByAlbumUserId(Long id);

    Optional<Album> findByAlbumNumeAndAlbumUserId(String albumNume, Long userId);


    @Query("SELECT a FROM Album a WHERE a.albumUserId = :userId AND a.albumId IN " +
            "(SELECT m.melodieAlbumId FROM Melodii m WHERE m.melodieId = :melodieId)")
    List<Album> findAlbumWithSongAndUser(@Param("melodieId") Long melodieId, @Param("userId") Long userId);

}
