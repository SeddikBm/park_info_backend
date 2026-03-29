package net.seddik.gestion_park_info_backend.web;

import lombok.AllArgsConstructor;
import net.seddik.gestion_park_info_backend.Service.AssignmentService;
import net.seddik.gestion_park_info_backend.dtos.AssignmentRequestDTO;
import net.seddik.gestion_park_info_backend.dtos.AssignmentResponseDTO;
import net.seddik.gestion_park_info_backend.enums.HealthStatus;
import net.seddik.gestion_park_info_backend.exception.*;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;

import java.io.ByteArrayInputStream;

import java.util.List;

@RestController
@AllArgsConstructor
@PreAuthorize("hasAnyAuthority('SCOPE_Administrateur_Stock','SCOPE_ADMIN')")
public class AssignmentRestController {

    private AssignmentService assignmentService;

    @PostMapping("/assignment")
    public AssignmentResponseDTO assign(@RequestBody AssignmentRequestDTO assignmentRequestDTO) throws FunctionalUserNotFoundException, MaterialNotFoundInStockException, MaterialNotFoundException {
        return assignmentService.materialAssignment(assignmentRequestDTO);
    }
    @GetMapping("/assignment/{materialId}")
    public List<AssignmentResponseDTO> assignmentHistory(@PathVariable Long materialId){
        return assignmentService.assignmentsHistory(materialId);
    }
    @GetMapping("/returnAssignment/{materialId}")
    public AssignmentResponseDTO returnAssignment(@PathVariable Long materialId, @RequestParam HealthStatus materialStatus, @RequestParam(required = false) String remarks) throws MaterialNotFoundException, AssignmentNotFoundException {
        return assignmentService.returnAssignment(materialId,materialStatus,remarks);
    }
    @PostMapping("/reassignment")
    public AssignmentResponseDTO reassign(@RequestBody AssignmentRequestDTO assignmentRequestDTO) throws MaterialNotFoundException, AssignmentNotFoundException, FunctionalUserNotFoundException, MaterialInStockException, ReassignmentImpossible {
        return assignmentService.materialReassignment(assignmentRequestDTO);
    }
    @GetMapping("/assignment/{id}/decharge")
    public ResponseEntity<InputStreamResource> getDecharge(@PathVariable Long id) throws FunctionalUserNotFoundException, MaterialNotFoundException, AssignmentNotFoundException, DivisionNotFoundException {
        ByteArrayInputStream pdf = assignmentService.generateAssignmentPDF(id);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=decharge.pdf");
        return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_PDF).body(new InputStreamResource(pdf));
    }
}
