package net.seddik.gestion_park_info_backend.dtos;

import lombok.Data;
import net.seddik.gestion_park_info_backend.enums.TicketStatus;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.Date;
@Data
public class TicketSearchDTO {
    private String subject;
    private String description;
    private Date creationDateFrom;
    private Date creationDateTo;
    private Date closingDateFrom;
    private Date closingDateTo;
    private TicketStatus status;
    private String functionalUserFullName;
    private String divisionName;
}
