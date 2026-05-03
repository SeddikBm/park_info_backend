package net.seddik.gestion_park_info_backend.Service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.seddik.gestion_park_info_backend.dtos.*;
import net.seddik.gestion_park_info_backend.entities.FunctionalUser;
import net.seddik.gestion_park_info_backend.entities.Intervention;
import net.seddik.gestion_park_info_backend.entities.Material;
import net.seddik.gestion_park_info_backend.entities.Ticket;
import net.seddik.gestion_park_info_backend.enums.TicketStatus;
import net.seddik.gestion_park_info_backend.exception.FunctionalUserNotFoundException;
import net.seddik.gestion_park_info_backend.exception.InterventionNotFoundException;
import net.seddik.gestion_park_info_backend.exception.MaterialNotFoundException;
import net.seddik.gestion_park_info_backend.exception.TicketNotFoundException;
import net.seddik.gestion_park_info_backend.exporter.TicketPdfExporter;
import net.seddik.gestion_park_info_backend.mappers.ParkInfoMapperImpl;
import net.seddik.gestion_park_info_backend.repositories.FunctionalUserRepository;
import net.seddik.gestion_park_info_backend.repositories.InterventionRepository;
import net.seddik.gestion_park_info_backend.repositories.MaterialRepository;
import net.seddik.gestion_park_info_backend.repositories.TicketRepository;
import net.seddik.gestion_park_info_backend.specification.FiltersSpecification;
import net.seddik.gestion_park_info_backend.specification.FiltersSpecificationImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.DateTimeException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;


@Service
@Slf4j
@Transactional
@AllArgsConstructor

public class TicketServiceImpl implements TicketService {

    private TicketRepository ticketRepository;
    private InterventionRepository interventionRepository;
    private FunctionalUserRepository functionalUserRepository;
    private ParkInfoMapperImpl dtoMapper;

    @Override
    public TicketResponseDTO createTicket(TicketRequestDTO ticketRequestDTO) throws FunctionalUserNotFoundException {
        FunctionalUser functionalUser = functionalUserRepository.findById(ticketRequestDTO.getFunctionalUserId()).orElseThrow(()->new FunctionalUserNotFoundException("FunctionalUser Not Found"));
        Ticket ticket = new Ticket();
        ticket.setFunctionalUser(functionalUser);
        ticket.setCreationDate(new Date());
        ticket.setDescription(ticketRequestDTO.getDescription());
        ticket.setSubject(ticketRequestDTO.getSubject());
        ticket.setStatus(TicketStatus.OUVERT);
        ticketRepository.save(ticket);
        return dtoMapper.fromTicket(ticket);
    }

    @Override
    public InterventionResponseDTO addIntervention(Long ticketId, Long technicianId) throws TicketNotFoundException, FunctionalUserNotFoundException {
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(()->new TicketNotFoundException("Ticket Not Found"));
        FunctionalUser technician = functionalUserRepository.findById(technicianId).orElseThrow(()-> new FunctionalUserNotFoundException("Technician Not Found"));
        Intervention intervention = new Intervention();
        ticket.setStatus(TicketStatus.EN_COURS);
        ticketRepository.save(ticket);
        intervention.setTicket(ticket);
        intervention.setInterventionDate(new Date());
        intervention.setDescription("Ce ticket est en cours de Résolution");
        intervention.setFunctionalUser(technician);
        interventionRepository.save(intervention);
        return dtoMapper.fromIntervention(intervention);
    }

    @Override
    public TicketResponseDTO closeTicket(Long ticketId,InterventionRequestDTO interventionRequestDTO) throws TicketNotFoundException {
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(()->new TicketNotFoundException("Ticket Not Found"));
        ticket.setStatus(TicketStatus.RÉSOLU);
        ticket.setClosingDate(interventionRequestDTO.getClosingDate());
        Intervention intervention = new Intervention();
        intervention.setTicket(ticket);
        intervention.setInterventionDate(new Date());
        intervention.setDescription(interventionRequestDTO.getDescription());
        FunctionalUser technician = functionalUserRepository.findById(interventionRequestDTO.getTechnicianId())
                .orElseThrow(() -> new RuntimeException("Technician not found"));
        intervention.setFunctionalUser(technician);
        ticketRepository.save(ticket);
        interventionRepository.save(intervention);
        return dtoMapper.fromTicket(ticket);
    }

    @Override
    public Page<TicketResponseDTO> getAllTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable).map(ticket -> dtoMapper.fromTicket(ticket));
    }


    @Override
    public ByteArrayInputStream exportTicketAsPdf(Long ticketId) throws TicketNotFoundException {
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException("Ticket Not Found"));
        TicketPdfExporter ticketPdfExporter = new TicketPdfExporter();
        return ticketPdfExporter.exportTicket(ticket);
    }
    @Override
    public Page<TicketResponseDTO> searchTicket(TicketSearchDTO ticketSearchDTO, Pageable pageable) {
        FiltersSpecification filtersSpecification = new FiltersSpecificationImpl();
        Specification<Ticket> specification = filtersSpecification.ticketSpecification(ticketSearchDTO);
        return ticketRepository.findAll(specification,pageable).map(ticket -> dtoMapper.fromTicket(ticket));
    }

    @Override
    public TicketResponseDTO getTicketById(Long id) throws TicketNotFoundException {
        Ticket ticket = ticketRepository.findById(id).orElseThrow(()->new TicketNotFoundException("Ticket Not Found"));
        return dtoMapper.fromTicket(ticket);
    }

    @Override
    public TicketResponseDTO updateTicket(Long id, TicketRequestDTO dto) throws TicketNotFoundException {
        Ticket ticket = ticketRepository.findById(id).orElseThrow(() -> new TicketNotFoundException("Ticket Not Found"));
        ticket.setSubject(dto.getSubject());
        ticket.setDescription(dto.getDescription());
        ticketRepository.save(ticket);
        return dtoMapper.fromTicket(ticket);
    }

    @Override
    public void deleteTicket(Long id) throws TicketNotFoundException {
        ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException("Ticket Not Found"));
        ticketRepository.deleteById(id);
    }

    @Override
    public TicketResponseDTO getTicketsByFunctionalUser(String email) throws FunctionalUserNotFoundException {
        FunctionalUser user = functionalUserRepository.findByEmail(email);
        if (user == null) throw new FunctionalUserNotFoundException("User Not Found");
        return dtoMapper.fromTicket(ticketRepository.findTopByFunctionalUserEmailAndStatusNotOrderByCreationDateDesc(email,TicketStatus.RÉSOLU).orElseThrow(() -> new FunctionalUserNotFoundException("Utilisateur introuvable avec l'email : " + email)));
    }

    @Override
    public Page<TicketResponseDTO> getTicketsByStatus(TicketStatus status, Pageable pageable) {
        return ticketRepository.findByStatus(status, pageable)
                .map(dtoMapper::fromTicket);
    }


    @Override
    public Page<TicketResponseDTO> getTicketsByStatusAndTechnician(TicketStatus status, String email, Pageable pageable) throws FunctionalUserNotFoundException {
        FunctionalUser technician = functionalUserRepository.findByEmail(email);
        if (technician == null) throw new FunctionalUserNotFoundException("Technician Not Found");
        if (status==TicketStatus.EN_COURS)
            return ticketRepository.findByStatusAndTechnicianEmail(status, email, pageable)
                .map(dtoMapper::fromTicket);
        return ticketRepository.findResolvedTickets(status, email, pageable).map(dtoMapper::fromTicket);
    }

    @Override
    public Page<TicketResponseDTO> getResolvedTicketsByFunctionalUser(String email, Pageable pageable) throws FunctionalUserNotFoundException {
        FunctionalUser user = functionalUserRepository.findByEmail(email);
        if (user == null) throw new FunctionalUserNotFoundException("User Not Found");
        return ticketRepository
                .findResolvedTicketsByUsers(TicketStatus.RÉSOLU, email, pageable)
                .map(dtoMapper::fromTicket);
    }

    @Override
    public Page<TicketResponseDTO> getTicketsByDivisionName(String divisionName, Pageable pageable) {
        return ticketRepository.findByFunctionalUserDivisionName(divisionName,pageable).map(ticket -> dtoMapper.fromTicket(ticket));
    }

    @Override
    public TicketResponseDTO addDescriptionToClosedTicket(Long ticketId, InterventionRequestDTO interventionRequestDTO) throws TicketNotFoundException {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket Not Found"));
        Intervention intervention = new Intervention();
        intervention.setDescription(interventionRequestDTO.getDescription());
        intervention.setTicket(ticket);
        FunctionalUser technician = functionalUserRepository.findById(interventionRequestDTO.getTechnicianId())
                .orElseThrow(() -> new RuntimeException("Technician not found"));
        intervention.setFunctionalUser(technician);
        intervention.setInterventionDate(ticket.getClosingDate());
        ticketRepository.save(ticket);
        interventionRepository.save(intervention);
        return dtoMapper.fromTicket(ticket);
    }

    @Override
    public TicketResponseDTO closeTicketByUser(Long ticketId) throws TicketNotFoundException {
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new TicketNotFoundException("Ticket Not Found"));
        ticket.setStatus(TicketStatus.RÉSOLU);
        ticket.setClosingDate(new Date());
        ticketRepository.save(ticket);
        return dtoMapper.fromTicket(ticket);
    }

    @Override
    public TicketStatsDTO getTicketStats() {
       /* TicketStatsDTO ticketStatsDTO = new TicketStatsDTO();
        ticketStatsDTO.setTicketsByStatus(dtoMapper.toMap(ticketRepository.countTicketsByStatus()));
        ticketStatsDTO.setTicketsByDivision(dtoMapper.toMap(ticketRepository.countTicketsByDivision()));
        ticketStatsDTO.setMonthlyAvgResolutionTimeDays(dtoMapper.toMapDoubleWithMonthNameAndYear(ticketRepository.getMonthlyAverageResolutionTimeDays()));
        ticketStatsDTO.setMonthlyCreations(dtoMapper.toMapWithMonthName(ticketRepository.countMonthlyTicketCreations()));
        ticketStatsDTO.setMonthlyClosures(dtoMapper.toMapWithMonthName(ticketRepository.countMonthlyTicketClosures()));
        return ticketStatsDTO;*/
        TicketStatsDTO stats = new TicketStatsDTO();
        stats.setCountOpenTickets(ticketRepository.countOpenTickets());
        stats.setCountInProgressTickets(ticketRepository.countInProgressTickets());
        stats.setCountResolvedTickets(ticketRepository.countResolvedTickets());

        // 2. Répartition par Statut et Division (String -> Long)
        stats.setTicketsByStatus(dtoMapper.toMap(ticketRepository.countTicketsByStatus()));
        stats.setTicketsByDivision(dtoMapper.toMap(ticketRepository.countTicketsByDivision()));

        // 3. Statistiques Mensuelles (Transforme "YYYY-MM" en "Mois Année")
        stats.setMonthlyCreations(dtoMapper.toMapLongWithMonthNameAndYear(ticketRepository.countMonthlyTicketCreations()));
        stats.setMonthlyClosures(dtoMapper.toMapLongWithMonthNameAndYear(ticketRepository.countMonthlyTicketClosures()));
        stats.setMonthlyAvgResolutionTimeHours(dtoMapper.toMapDoubleWithMonthNameAndYear(ticketRepository.getMonthlyAverageResolutionTimeHours()));

        // 4. Statistiques Journalières (Utilise la date brute "YYYY-MM-DD")
        stats.setDailyCreations(dtoMapper.toMap(ticketRepository.countDailyTicketsCreations()));
        stats.setDailyClosures(dtoMapper.toMap(ticketRepository.countDailyTicketClosures()));
        // Utilisation du nouveau petit mapper ajouté à l'étape 1
        stats.setDailyAvgResolutionTimeHours(dtoMapper.toMapDouble(ticketRepository.getDailyAverageResolutionTimeHours()));

        return stats;
    }


}

