package net.seddik.gestion_park_info_backend.Service;


import net.seddik.gestion_park_info_backend.dtos.AssignmentRequestDTO;
import net.seddik.gestion_park_info_backend.dtos.AssignmentResponseDTO;
import net.seddik.gestion_park_info_backend.enums.HealthStatus;
import net.seddik.gestion_park_info_backend.exception.*;

import java.io.ByteArrayInputStream;
import java.util.List;

public interface AssignmentService {
    AssignmentResponseDTO materialAssignment(AssignmentRequestDTO assignmentRequestDTO) throws MaterialNotFoundException, FunctionalUserNotFoundException, MaterialNotFoundInStockException;

    List<AssignmentResponseDTO> assignmentsHistory(Long materialId);

    AssignmentResponseDTO returnAssignment(Long materialId, HealthStatus materialStatus, String remark ) throws MaterialNotFoundException, AssignmentNotFoundException;

    AssignmentResponseDTO materialReassignment(AssignmentRequestDTO assignmentRequestDTO) throws MaterialNotFoundException, AssignmentNotFoundException, FunctionalUserNotFoundException, MaterialInStockException, ReassignmentImpossible;

    ByteArrayInputStream generateAssignmentPDF(Long assignmentId) throws MaterialNotFoundException, FunctionalUserNotFoundException, DivisionNotFoundException, AssignmentNotFoundException;
}
