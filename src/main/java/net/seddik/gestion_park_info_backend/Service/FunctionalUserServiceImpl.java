package net.seddik.gestion_park_info_backend.Service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.seddik.gestion_park_info_backend.dtos.FunctionalUserDTO;
import net.seddik.gestion_park_info_backend.dtos.FunctionalUserSearchDTO;
import net.seddik.gestion_park_info_backend.entities.Division;
import net.seddik.gestion_park_info_backend.entities.FunctionalUser;
import net.seddik.gestion_park_info_backend.enums.Function;
import net.seddik.gestion_park_info_backend.exception.DivisionNotFoundException;
import net.seddik.gestion_park_info_backend.exception.FunctionalUserNotFoundException;
import net.seddik.gestion_park_info_backend.mappers.ParkInfoMapperImpl;
import net.seddik.gestion_park_info_backend.repositories.DivisionRepository;
import net.seddik.gestion_park_info_backend.repositories.FunctionalUserRepository;
import net.seddik.gestion_park_info_backend.specification.FiltersSpecification;
import net.seddik.gestion_park_info_backend.specification.FiltersSpecificationImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
@AllArgsConstructor

public class FunctionalUserServiceImpl implements FunctionalUserService {

    private FunctionalUserRepository functionalUserRepository;
    private DivisionRepository divisionRepository;
    private ParkInfoMapperImpl dtoMapper;



    @Override
    public FunctionalUserDTO save(FunctionalUserDTO functionalUserDTO) throws DivisionNotFoundException {
        log.info("Saving FunctionalUser...");
        Division division = divisionRepository.findByName(functionalUserDTO.getDivisionName()).orElseThrow(() -> new DivisionNotFoundException("Division not found"));
        FunctionalUser functionalUser = dtoMapper.fromFunctionalDTO(functionalUserDTO);
        functionalUser.setDivision(division);
        FunctionalUser functionalUserSaved = functionalUserRepository.save(functionalUser);
        log.info("FunctionalUser saved successfully with ID: {}",functionalUser.getId());
        return dtoMapper.fromFunctional(functionalUserSaved);
    }

    @Override
    public FunctionalUserDTO functionalUser (Long id) throws FunctionalUserNotFoundException {
        log.info("Fetching FunctionalUser with ID: {}",id);
        FunctionalUser functionalUser = functionalUserRepository.findById(id).orElseThrow(() -> new FunctionalUserNotFoundException("FunctionalUser not found"));
        FunctionalUserDTO functionalUserDTO = dtoMapper.fromFunctional(functionalUser);
        return functionalUserDTO;
    }

    @Override
    public Page<FunctionalUserDTO> ListFunctionalUsers(Pageable pageable) {
        log.info("Fetching Paginated List of all FunctionalUsers...");
        Page<FunctionalUser> functionalUsersPage = functionalUserRepository.findAll(pageable);
        return functionalUsersPage.map(functionalUser -> {
            FunctionalUserDTO functionalUserDTO = dtoMapper.fromFunctional(functionalUser);
            functionalUserDTO.setDivisionName(functionalUser.getDivision().getName());
            return functionalUserDTO;
        });
    }

    @Override
    public FunctionalUserDTO update(Long id, FunctionalUserDTO functionalUserDTO) throws DivisionNotFoundException {
        log.info("Updating FunctionalUser with ID: {}", id);
        Division division = divisionRepository.findByName(functionalUserDTO.getDivisionName()).orElseThrow(() -> new DivisionNotFoundException("Division not found"));
        FunctionalUser functionalUser = dtoMapper.fromFunctionalDTO(functionalUserDTO);
        functionalUser.setDivision(division);
        functionalUser.setId(id);
        FunctionalUser functionalUserSaved = functionalUserRepository.save(functionalUser);
        return dtoMapper.fromFunctional(functionalUserSaved);
    }

    @Override
    public void deleteById(Long id) {
        log.info("Deleting FunctionalUser with ID: {}", id);
        functionalUserRepository.deleteById(id);
    }

    @Override
    public List<FunctionalUserDTO> getUsersByRole(Function function) {
        return functionalUserRepository.findByFunction(function).stream()
                .map(functionalUser -> dtoMapper.fromFunctional(functionalUser))
                .collect(Collectors.toList());
    }

    @Override
    public Page<FunctionalUserDTO> searchFunctionalUsers(FunctionalUserSearchDTO functionalUserSearchDTO, Pageable pageable) {
        FiltersSpecification filtersSpecification = new FiltersSpecificationImpl();
        Specification<FunctionalUser> specification = filtersSpecification.functionalUserSpecification(functionalUserSearchDTO);
        Page<FunctionalUser> page = functionalUserRepository.findAll(specification, pageable);
        return page.map(functionalUser -> dtoMapper.fromFunctional(functionalUser));
    }

    @Override
    public List<String> getAllFunctions() {
        return Arrays.stream(Function.values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAllDivisionNames() {
        return divisionRepository.findAll()
                .stream()
                .map(Division::getName)
                .collect(Collectors.toList());
    }

    @Override
    public List<FunctionalUserDTO> getUsersByDivision(String divisionName) {
        return functionalUserRepository.findByDivisionName(divisionName).stream()
                .map(functionalUser -> dtoMapper.fromFunctional(functionalUser))
                .collect(Collectors.toList());
    }

    @Override
    public FunctionalUserDTO getUserByEmail(String email) {
        FunctionalUser functionalUser = functionalUserRepository.findByEmail(email);
        return dtoMapper.fromFunctional(functionalUser);
    }
}
