package net.seddik.gestion_park_info_backend.dtos;

import jakarta.persistence.*;
import lombok.*;
import net.seddik.gestion_park_info_backend.enums.TicketStatus;

import java.util.Date;

@Getter @Setter
public class TicketRequestDTO {
    private Long functionalUserId;
    private String subject;
    private String description;
}
