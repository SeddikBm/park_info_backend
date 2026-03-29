package net.seddik.gestion_park_info_backend.repositories;

import net.seddik.gestion_park_info_backend.entities.Intervention;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InterventionRepository extends JpaRepository<Intervention,Long> {
    Optional<Intervention> findFirstByTicketIdOrderByInterventionDateDesc(Long ticketId);

}
