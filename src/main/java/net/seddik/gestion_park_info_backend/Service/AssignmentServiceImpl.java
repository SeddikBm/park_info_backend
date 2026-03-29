package net.seddik.gestion_park_info_backend.Service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.seddik.gestion_park_info_backend.dtos.AssignmentRequestDTO;
import net.seddik.gestion_park_info_backend.dtos.AssignmentResponseDTO;
import net.seddik.gestion_park_info_backend.entities.Assignment;
import net.seddik.gestion_park_info_backend.entities.Division;
import net.seddik.gestion_park_info_backend.entities.FunctionalUser;
import net.seddik.gestion_park_info_backend.entities.Material;
import net.seddik.gestion_park_info_backend.enums.HealthStatus;
import net.seddik.gestion_park_info_backend.exception.*;
import net.seddik.gestion_park_info_backend.exporter.AssignmentPdfExporter;
import net.seddik.gestion_park_info_backend.mappers.ParkInfoMapperImpl;
import net.seddik.gestion_park_info_backend.repositories.AssignmentRepository;
import net.seddik.gestion_park_info_backend.repositories.FunctionalUserRepository;
import net.seddik.gestion_park_info_backend.repositories.MaterialRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
@Transactional

public class AssignmentServiceImpl implements AssignmentService{

    private MaterialRepository materialRepository;
    private FunctionalUserRepository functionalUserRepository;
    private AssignmentRepository assignmentRepository;
    private ParkInfoMapperImpl dtoMapper;
    @Override
    public AssignmentResponseDTO materialAssignment(AssignmentRequestDTO assignmentRequestDTO) throws MaterialNotFoundException, FunctionalUserNotFoundException, MaterialNotFoundInStockException {
        log.info("creating a material assignment");
        Material material = materialRepository.findById(assignmentRequestDTO.getMaterialId()).orElseThrow(() -> new MaterialNotFoundException("Material Not Found"));
        if(material.getInStock()!=true)
            throw new MaterialNotFoundInStockException("Material Doesn't exist in Stock");
        FunctionalUser functionalUser = functionalUserRepository.findById(assignmentRequestDTO.getFunctionalUserId()).orElseThrow(() -> new FunctionalUserNotFoundException("Functional User Not Found"));
        Assignment assignment = new Assignment();
        assignment.setMaterial(material);
        assignment.setFunctionalUser(functionalUser);
        assignment.setAssignmentDate(new Date());
        assignment.setRemark(assignmentRequestDTO.getRemarks());
        assignmentRepository.save(assignment);

        material.setInStock(false);
        material.setDivision(functionalUser.getDivision());
        materialRepository.save(material);
        return dtoMapper.fromAssignment(assignment);
    }

    @Override
    public List<AssignmentResponseDTO> assignmentsHistory(Long materialId) {
        log.info("getting history of assignments");
        return assignmentRepository.findByMaterialId(materialId).stream().map(assignment -> dtoMapper.fromAssignment(assignment)).collect(Collectors.toList());
    }

    @Override
    public AssignmentResponseDTO returnAssignment(Long materialId, HealthStatus materialStatus, String remark) throws MaterialNotFoundException, AssignmentNotFoundException {
        log.info("returning a material to the stock");
        Material material = materialRepository.findById(materialId).orElseThrow(()->new MaterialNotFoundException("Material Not Found"));
        Assignment lastAssignment = assignmentRepository.findTopByMaterialIdOrderByAssignmentDateDesc(materialId).orElseThrow(()-> new AssignmentNotFoundException("Material Doesn't assigned before"));
        lastAssignment.setReturnDate(new Date());
        lastAssignment.setRemark(remark);
        assignmentRepository.save(lastAssignment);

        material.setInStock(true);
        material.setDivision(null);
        material.setHealthStatus(materialStatus);
        materialRepository.save(material);
        return dtoMapper.fromAssignment(lastAssignment);
    }

    @Override
    public AssignmentResponseDTO materialReassignment(AssignmentRequestDTO assignmentRequestDTO) throws MaterialNotFoundException, AssignmentNotFoundException, FunctionalUserNotFoundException, MaterialInStockException, ReassignmentImpossible {
        log.info("reassigning a material to another user");
        Material material = materialRepository.findById(assignmentRequestDTO.getMaterialId()).orElseThrow(()-> new MaterialNotFoundException("Material Not Found"));
        if(material.getInStock())
            throw new MaterialInStockException("Cannot reassign a material that is already in stock");

        Assignment currentAssignment = assignmentRepository.findTopByMaterialIdAndReturnDateNullOrderByAssignmentDateDesc(material.getId()).orElseThrow(()-> new AssignmentNotFoundException("There is any current assignment for this material"));
        FunctionalUser functionalUser = functionalUserRepository.findById(assignmentRequestDTO.getFunctionalUserId()).orElseThrow(()-> new FunctionalUserNotFoundException("Functional User Not Found"));
        if (currentAssignment.getFunctionalUser().equals(functionalUser))
            throw new ReassignmentImpossible("Impossible To Reassign Material To Same User");
        currentAssignment.setReturnDate(new Date());
        assignmentRepository.save(currentAssignment);
        Assignment assignment = new Assignment();
        assignment.setMaterial(material);
        assignment.setFunctionalUser(functionalUser);
        assignment.setAssignmentDate(new Date());
        assignment.setRemark(assignmentRequestDTO.getRemarks());
        material.setDivision(functionalUser.getDivision());
        materialRepository.save(material);
        assignmentRepository.save(assignment);
        return dtoMapper.fromAssignment(assignment);
    }

    @Override
    public ByteArrayInputStream generateAssignmentPDF(Long assignmentId) throws AssignmentNotFoundException {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException("Assignment Not Found"));
        Material material = assignment.getMaterial();
        FunctionalUser user = assignment.getFunctionalUser();
        Division division = user.getDivision();
        AssignmentPdfExporter assignmentPdfExporter = new AssignmentPdfExporter();
        return assignmentPdfExporter.exportAssignment(assignment, material, user, division);
    }
}


