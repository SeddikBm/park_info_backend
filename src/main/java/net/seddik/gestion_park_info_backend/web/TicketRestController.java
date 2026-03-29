package net.seddik.gestion_park_info_backend.web;

import lombok.AllArgsConstructor;
import net.seddik.gestion_park_info_backend.Service.TicketService;
import net.seddik.gestion_park_info_backend.dtos.*;
import net.seddik.gestion_park_info_backend.enums.TicketStatus;
import net.seddik.gestion_park_info_backend.exception.FunctionalUserNotFoundException;
import net.seddik.gestion_park_info_backend.exception.MaterialNotFoundException;
import net.seddik.gestion_park_info_backend.exception.TicketNotFoundException;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@AllArgsConstructor
@PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_Administrateur_Réseau')")
public class TicketRestController {
    private TicketService ticketService;
    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_Administrateur_Stock','SCOPE_Utilisateur_Simple','SCOPE_ADMIN')")
    @PostMapping("/tickets")
    public TicketResponseDTO createTicket(@RequestBody TicketRequestDTO ticketRequestDTO) throws FunctionalUserNotFoundException, MaterialNotFoundException {
        return ticketService.createTicket(ticketRequestDTO);
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_Administrateur_Stock','SCOPE_Utilisateur_Simple','SCOPE_ADMIN')")
    @GetMapping("/tickets/{id}")
    public TicketResponseDTO getTicket(@PathVariable Long id) throws TicketNotFoundException {
        return ticketService.getTicketById(id);
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_Administrateur_Stock','SCOPE_Utilisateur_Simple','SCOPE_ADMIN')")
    @PutMapping("tickets/{id}")
    public TicketResponseDTO updateTicket(@PathVariable Long id, @RequestBody TicketRequestDTO ticketRequestDTO)
            throws TicketNotFoundException {
        return ticketService.updateTicket(id, ticketRequestDTO);
    }

    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_Administrateur_Stock','SCOPE_Utilisateur_Simple','SCOPE_ADMIN')")
    @DeleteMapping("tickets/{id}/delete")
    public void deleteTicket(@PathVariable Long id) throws TicketNotFoundException {
        ticketService.deleteTicket(id);
    }

    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_Administrateur_Stock','SCOPE_Utilisateur_Simple','SCOPE_ADMIN')")
    @GetMapping("/tickets/functionalUser")
    public TicketResponseDTO getTicketByFunctionalUser(
            @RequestParam String email) throws FunctionalUserNotFoundException {
        return ticketService.getTicketsByFunctionalUser(email);
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_Administrateur_Stock','SCOPE_Utilisateur_Simple','SCOPE_ADMIN')")
    @GetMapping("/tickets/{id}/closeByUser")
    public TicketResponseDTO closeTicketByFunctionalUser(@PathVariable Long id)
            throws TicketNotFoundException {
        return ticketService.closeTicketByUser(id);
    }

    @GetMapping("/tickets/openTickets")
    public Page<TicketResponseDTO> getAllOpenTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("creationDate").descending());
        return ticketService.getTicketsByStatus(TicketStatus.OUVERT, pageable);
    }

    @GetMapping("/tickets/ticketByStatusAndTechnical")
    public Page<TicketResponseDTO> getTicketsByStatusAndTechnical(
            @RequestParam String ticketStatus,
            @RequestParam String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int pageSize) throws FunctionalUserNotFoundException {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("creationDate").descending());
        if (ticketStatus.equalsIgnoreCase(TicketStatus.RÉSOLU.name()))
            pageable = PageRequest.of(page, pageSize, Sort.by("closingDate").descending());
        return ticketService.getTicketsByStatusAndTechnician(
                TicketStatus.valueOf(ticketStatus), email, pageable);
    }

    @GetMapping("/tickets/resolvedTicketsByFunctionalUser")
    public Page<TicketResponseDTO> getResolvedTicketsByFunctionalUser(
            @RequestParam String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int pageSize) throws FunctionalUserNotFoundException {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("closingDate").descending());
        return ticketService.getResolvedTicketsByFunctionalUser(email, pageable);
    }

    @GetMapping("/tickets/{ticketId}/intervention")
    public InterventionResponseDTO addIntervention(
            @PathVariable Long ticketId,
            @RequestParam Long technicianId)
            throws TicketNotFoundException, FunctionalUserNotFoundException {
        return ticketService.addIntervention(ticketId, technicianId);
    }

    @PostMapping("/tickets/{ticketId}/close")
    public TicketResponseDTO closeTicket(
            @PathVariable Long ticketId,
            @RequestBody InterventionRequestDTO interventionRequestDTO)
            throws TicketNotFoundException{
        return ticketService.closeTicket(ticketId,interventionRequestDTO);
    }

    @GetMapping("/tickets/{ticketId}/export/pdf")
    public ResponseEntity<byte[]> exportTicketPdf(@PathVariable Long ticketId)
            throws TicketNotFoundException {
        ByteArrayInputStream pdf = ticketService.exportTicketAsPdf(ticketId);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=ticket_" + ticketId + ".pdf");
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf.readAllBytes());
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_ADMIN')")
    @GetMapping("/tickets/div")
    public Page<TicketResponseDTO> getTicketByDivisionName(
            @RequestParam String divisionName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("creationDate").descending());
        return ticketService.getTicketsByDivisionName(divisionName, pageable);
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_ADMIN')")
    @GetMapping("/tickets/status")
    public List<String> getTicketStatus() {
        return Arrays.stream(TicketStatus.values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyAuthority('SCOPE_Responsable_Division','SCOPE_Administrateur_Réseau','SCOPE_ADMIN')")
    @PostMapping("/tickets/search")
    public Page<TicketResponseDTO> searchTicket(
            @RequestBody TicketSearchDTO ticketSearchDTO,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("creationDate").descending());
        return ticketService.searchTicket(ticketSearchDTO, pageable);
    }

    @PostMapping("/tickets/{ticketId}/addDescription")
    public TicketResponseDTO addDescriptionToClosedTicket(
            @PathVariable Long ticketId,
            @RequestBody InterventionRequestDTO interventionRequestDTO
            ) throws TicketNotFoundException {
        return ticketService.addDescriptionToClosedTicket(ticketId,interventionRequestDTO);
    }

    @GetMapping("/tickets/stats")
    public TicketStatsDTO getTicketStats() {
        return ticketService.getTicketStats();
    }

    @GetMapping("/tickets")
    public Page<TicketResponseDTO> getAllTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("creationDate").descending());
        return ticketService.getAllTickets(pageable);
    }

}
