package net.seddik.gestion_park_info_backend.dtos;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class TicketStatsDTO {
    private Long countOpenTickets;
    private Long countInProgressTickets;
    private Long countResolvedTickets;
    private Map<String, Long> ticketsByDivision;
    private Map<String, Long> ticketsByStatus;
    private Map<String, Double> monthlyAvgResolutionTimeHours;
    private Map<String, Double> dailyAvgResolutionTimeHours;
    private Map<String, Long> monthlyCreations;
    private Map<String, Long> monthlyClosures;
    private Map<String, Long> dailyCreations;
    private Map<String, Long> dailyClosures;
}

