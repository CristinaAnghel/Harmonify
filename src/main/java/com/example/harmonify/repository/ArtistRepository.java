/**
 * Interfata Repository pentru accesul la datele din tabela 'Artist'
 * Extinde JpaRepository pentru operatii CRUD standard
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.repository;

import com.example.harmonify.model.Artist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArtistRepository extends JpaRepository<Artist,Long> {

    List<Artist> findByArtistUserID(Long id);

    Optional<Artist> findByArtistIDAndArtistUserID(Long artistID, Long userID);

    Optional<Artist> findByArtistNumeAndArtistUserID(String nume, Long userId);

}
