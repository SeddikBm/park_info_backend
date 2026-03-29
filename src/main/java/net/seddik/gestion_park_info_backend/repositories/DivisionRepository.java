package net.seddik.gestion_park_info_backend.repositories;

import net.seddik.gestion_park_info_backend.entities.Division;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DivisionRepository extends JpaRepository<Division,Long> {
    Optional<Division> findByName(String name);
}
