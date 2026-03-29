package net.seddik.gestion_park_info_backend.dtos;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class TicketStatsDTO {
    private long countOpenTickets;
    private long countInProgressTickets;
    private long countResolvedTickets;
    private Map<String,Long> ticketsByDivision;
    private Map<String,Long> ticketsByStatus;
    private Map<String,Double> monthlyAvgResolutionTimeDays;
    private Map<String,Double> monthlyAvgResolutionTimeHours;
    private Map<String,Long> monthlyCreations;
    private Map<String,Long> monthlyClosures;
    private Map<String,Long> dailyCreations;
    private Map<String,Long> dailyClosures;
}
