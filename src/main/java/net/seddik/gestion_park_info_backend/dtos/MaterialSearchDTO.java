package net.seddik.gestion_park_info_backend.dtos;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import net.seddik.gestion_park_info_backend.enums.HealthStatus;
import net.seddik.gestion_park_info_backend.enums.MaterialCategory;

import java.time.LocalDate;
import java.util.Date;

@Getter @Setter
public class MaterialSearchDTO {
        private String inventoryNumber;
        private Boolean inStock;
        private MaterialCategory category;
        private HealthStatus healthStatus;
        private String divisionName;
        private Date acquisitionDateFrom;
        private Date acquisitionDateTo;
        private Date warrantyEndDateFrom;
        private Date warrantyEndDateTo;
}
