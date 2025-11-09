package com.linhkien_pc.linhkien_pc_backend.catalog.repository;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Manufacturer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {

    Optional<Manufacturer> findBySlug(String slug);
}