package net.seddik.gestion_park_info_backend.Service;

import net.seddik.gestion_park_info_backend.dtos.FunctionalUserDTO;
import net.seddik.gestion_park_info_backend.dtos.FunctionalUserSearchDTO;
import net.seddik.gestion_park_info_backend.entities.FunctionalUser;
import net.seddik.gestion_park_info_backend.enums.Function;
import net.seddik.gestion_park_info_backend.exception.DivisionNotFoundException;
import net.seddik.gestion_park_info_backend.exception.FunctionalUserNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FunctionalUserService {

    FunctionalUserDTO save(FunctionalUserDTO functional) throws DivisionNotFoundException;

    FunctionalUserDTO functionalUser (Long id) throws FunctionalUserNotFoundException;

    Page<FunctionalUserDTO> ListFunctionalUsers(Pageable pageable);

    FunctionalUserDTO update(Long id, FunctionalUserDTO functionalUser) throws DivisionNotFoundException;

    void deleteById(Long id);

    List<FunctionalUserDTO> getUsersByRole(Function function);

    Page<FunctionalUserDTO> searchFunctionalUsers(FunctionalUserSearchDTO functionalUserSearchDTO, Pageable pageable);

    List<String> getAllFunctions();

    List<String> getAllDivisionNames();

    List<FunctionalUserDTO> getUsersByDivision(String divisionName);

    FunctionalUserDTO getUserByEmail(String email);
}
