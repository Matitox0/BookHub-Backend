package com.example.Bookhub_EP3.repository;

import com.example.Bookhub_EP3.model.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RegionRepository extends JpaRepository<Region, Integer> {
    Optional<Region> findByNombreIgnoreCase(String nombre);
}