package net.seddik.gestion_park_info_backend.repositories;

import net.seddik.gestion_park_info_backend.entities.FunctionalUser;
import net.seddik.gestion_park_info_backend.enums.Function;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface FunctionalUserRepository extends JpaRepository<FunctionalUser,Long> , JpaSpecificationExecutor<FunctionalUser> {
    List<FunctionalUser> findByFunction(Function function);
    List<FunctionalUser> findByDivisionName(String divisionName);
    FunctionalUser findByEmail(String email);
}
