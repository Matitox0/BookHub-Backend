package com.example.Bookhub_EP3.repository;

import com.example.Bookhub_EP3.model.Libro;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Integer> {
    List<Libro> findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(String titulo, String autor);

    boolean existsByTituloIgnoreCaseAndAutorIgnoreCase(String titulo, String autor);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select libro from Libro libro where libro.idLibros = :id")
    java.util.Optional<Libro> findByIdForUpdate(@Param("id") Integer id);
}
