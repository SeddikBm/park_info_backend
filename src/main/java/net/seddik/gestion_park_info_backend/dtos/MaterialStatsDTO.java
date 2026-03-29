package net.seddik.gestion_park_info_backend.dtos;

import lombok.Data;

import java.util.Map;
@Data
public class MaterialStatsDTO {
    private Long totalInStock;
    private Long countMaterial;
    private Long countAffectedMaterial;
    private Map<String, Long> distributionByDivision;
    private Map<String, Long> distributionByCategory;
    private Map<String, Long> distributionByHealthStatus;
    private Map<String, Long> monthlyAssignment;
    private Map<String, Long> monthlyReturnAssignment;
    private Map<String, Long> dailyAssignment;
    private Map<String, Long> dailyReturnAssignment;
}
