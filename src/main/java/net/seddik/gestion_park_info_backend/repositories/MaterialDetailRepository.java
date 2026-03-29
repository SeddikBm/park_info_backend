package net.seddik.gestion_park_info_backend.repositories;

import net.seddik.gestion_park_info_backend.entities.MaterialDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialDetailRepository extends JpaRepository<MaterialDetail,Long> {
}
