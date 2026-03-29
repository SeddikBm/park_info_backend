package net.seddik.gestion_park_info_backend.repositories;

import net.seddik.gestion_park_info_backend.entities.Material;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material,Long>, JpaSpecificationExecutor<Material> {
    @Query("select count(m) from Material m where m.inStock = true")
    Long countMaterialInStock();

    @Query("select count(m) from Material m")
    Long countAllMaterial();

    @Query("select count(m) from Material m where m.inStock = false")
    Long countAffectedMaterial();

    @Query("select m.category, count(m) from Material m group by m.category")
    List<Object[]> countByCategory();

    @Query("select m.division.name, count(m) from Material m where m.division.name is not null group by m.division.name")
    List<Object[]> countByDivision();

    @Query("select m.healthStatus, count(m) from Material m group by m.healthStatus")
    List<Object[]> countByHealthStatus();

    Page<Material> findAllByDivisionName(Pageable pageable, String divisionName);
}