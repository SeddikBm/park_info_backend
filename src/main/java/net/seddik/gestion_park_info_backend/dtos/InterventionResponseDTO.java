package net.seddik.gestion_park_info_backend.dtos;

import lombok.Data;

import java.util.Date;

@Data
public class InterventionResponseDTO {
    private Long id;
    private Date interventionDate;
    private String description;
    private String technicianFullName;
}
