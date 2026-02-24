/**
 * Interfata Repository pentru accesul la datele din tabela 'User'
 * Extinde JpaRepository pentru operatii CRUD standard
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */


package com.example.harmonify.repository;

import com.example.harmonify.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    User findByUserEmail(String email);

}
