package net.seddik.gestion_park_info_backend.dtos;

import jakarta.persistence.*;
import lombok.*;
import net.seddik.gestion_park_info_backend.enums.HealthStatus;
import net.seddik.gestion_park_info_backend.enums.MaterialCategory;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;


@Getter @Setter
public class MaterialDTO {
    private Long id;
    private String inventoryNumber;
    private MaterialCategory category;
    private String divisionName;
    private String serialNumber;
    private Date aquisitionDate;
    private boolean inStock;
    private Date warrantyEndDate;
    @Enumerated(EnumType.STRING)
    private HealthStatus healthStatus;
    private String imageUrl;
    private List<MaterialDetailDTO> materialDetailDTOS;
}
