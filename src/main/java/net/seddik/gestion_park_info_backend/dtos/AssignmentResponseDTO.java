package net.seddik.gestion_park_info_backend.dtos;

import lombok.Getter;
import lombok.Setter;
import net.seddik.gestion_park_info_backend.enums.MaterialCategory;

import java.time.LocalDate;
import java.util.Date;

@Getter
@Setter
public class AssignmentResponseDTO {
    private Long id;
    private String inventoryNumber;
    private MaterialCategory materialCategory;
    private String materialBrand;
    private String materialType;
    private String fullName;
    private String cin;
    private String divisionName;
    private Date assignmentDate;
    private String remarks;
    private Date returnDate;
}
