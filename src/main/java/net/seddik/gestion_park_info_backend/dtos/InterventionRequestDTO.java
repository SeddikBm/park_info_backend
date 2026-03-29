package net.seddik.gestion_park_info_backend.dtos;

import lombok.*;

import java.time.LocalDate;
import java.util.Date;
@Getter @Setter

public class InterventionRequestDTO {
    private Date closingDate;
    private String description;
    private Long technicianId;
}
