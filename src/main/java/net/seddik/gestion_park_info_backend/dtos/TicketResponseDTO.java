package net.seddik.gestion_park_info_backend.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;
import net.seddik.gestion_park_info_backend.entities.Intervention;
import net.seddik.gestion_park_info_backend.enums.TicketStatus;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Data
public class TicketResponseDTO {
    private Long id;
    private String subject;
    private String description;
    private Date creationDate;
    private Date closingDate;
    @Enumerated(EnumType.STRING)
    private TicketStatus status;
    private String functionalUserFullName;
    private String divisionName;
    private List<InterventionResponseDTO> interventions;
}
