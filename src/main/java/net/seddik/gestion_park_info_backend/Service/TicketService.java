package net.seddik.gestion_park_info_backend.Service;

import net.seddik.gestion_park_info_backend.dtos.*;
import net.seddik.gestion_park_info_backend.entities.Ticket;
import net.seddik.gestion_park_info_backend.enums.TicketStatus;
import net.seddik.gestion_park_info_backend.exception.FunctionalUserNotFoundException;
import net.seddik.gestion_park_info_backend.exception.MaterialNotFoundException;
import net.seddik.gestion_park_info_backend.exception.TicketNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

public interface TicketService {

    TicketResponseDTO createTicket(TicketRequestDTO ticketRequestDTO) throws FunctionalUserNotFoundException;
    InterventionResponseDTO addIntervention(Long ticketId,Long technicianId) throws TicketNotFoundException, FunctionalUserNotFoundException;
    TicketResponseDTO closeTicket(Long ticketId,InterventionRequestDTO interventionRequestDTO) throws TicketNotFoundException;
    Page<TicketResponseDTO> getAllTickets(Pageable pageable);
    ByteArrayInputStream exportTicketAsPdf(Long ticketId) throws TicketNotFoundException;
    TicketStatsDTO getTicketStats();
    Page<TicketResponseDTO> searchTicket(TicketSearchDTO ticketSearchDTO, Pageable pageable);
    TicketResponseDTO getTicketById(Long id) throws TicketNotFoundException;
    TicketResponseDTO updateTicket(Long id, TicketRequestDTO dto) throws TicketNotFoundException;
    void deleteTicket(Long id) throws TicketNotFoundException;
    TicketResponseDTO getTicketsByFunctionalUser(String email) throws FunctionalUserNotFoundException;
    Page<TicketResponseDTO> getTicketsByStatus(TicketStatus status, Pageable pageable);
    Page<TicketResponseDTO> getTicketsByStatusAndTechnician(TicketStatus status, String email, Pageable pageable) throws FunctionalUserNotFoundException;
    Page<TicketResponseDTO> getResolvedTicketsByFunctionalUser(String email, Pageable pageable) throws FunctionalUserNotFoundException;
    Page<TicketResponseDTO> getTicketsByDivisionName(String divisionName, Pageable pageable);
    TicketResponseDTO addDescriptionToClosedTicket(Long ticketId, InterventionRequestDTO interventionRequestDTO) throws TicketNotFoundException;
    TicketResponseDTO closeTicketByUser(Long ticketId) throws TicketNotFoundException;

}
