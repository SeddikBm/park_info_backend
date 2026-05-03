package net.seddik.gestion_park_info_backend.repositories;

import net.seddik.gestion_park_info_backend.entities.Ticket;
import net.seddik.gestion_park_info_backend.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket,Long>, JpaSpecificationExecutor<Ticket> {
    Optional<Ticket> findTopByFunctionalUserEmailAndStatusNotOrderByCreationDateDesc(
            String email,
            TicketStatus status);
    Page<Ticket> findByStatus(TicketStatus status, Pageable pageable);

    @Query("""
SELECT t FROM Ticket t
WHERE t.status = :status
AND EXISTS (
    SELECT i FROM Intervention i
    WHERE i.ticket = t
    AND i.interventionDate = (
        SELECT MAX(i2.interventionDate)
        FROM Intervention i2
        WHERE i2.ticket = t
    )
    AND i.functionalUser.email = :email
    AND i.description = 'Ce ticket est en cours de Résolution'
)
""")
    Page<Ticket> findResolvedTicketsByUsers(
            @Param("status") TicketStatus status,
            @Param("email") String email,
            Pageable pageable);
    @Query("""
SELECT t FROM Ticket t
WHERE t.status = :status
AND EXISTS (
    SELECT i FROM Intervention i
    WHERE i.ticket = t
    AND i.interventionDate = (
        SELECT MAX(i2.interventionDate)
        FROM Intervention i2
        WHERE i2.ticket = t
    )
    AND i.functionalUser.email = :email
    AND i.description <> 'Ce ticket est en cours de Résolution'
)
""")
    Page<Ticket> findResolvedTickets(
            @Param("status") TicketStatus status,
            @Param("email") String email,
            Pageable pageable);


    @Query("SELECT DISTINCT t FROM Ticket t JOIN t.interventions i " +
            "WHERE t.status = :status " +
            "AND i.functionalUser.email = :email")
    Page<Ticket> findByStatusAndTechnicianEmail(
            @Param("status") TicketStatus status,
            @Param("email") String email,
            Pageable pageable);

    Page<Ticket> findByFunctionalUserDivisionName(String divisionName, Pageable pageable);


    /*  @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = 'OPEN'")
    Long countOpenTickets();

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = 'IN_PROGRESS'")
    Long countInProgressTickets();

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = 'RESOLVED'")
    Long countResolvedTickets();

    @Query("select t.functionalUser.division.name, count(t) from Ticket t group by t.functionalUser.division.name ")
    List<Object[]> countTicketsByDivision();
    @Query("select t.status, count(t) from Ticket t group by t.status")
    List<Object[]> countTicketsByStatus();
    @Query("select month(t.creationDate), COUNT(t) FROM Ticket t GROUP BY month(t.creationDate)")
    List<Object[]> countMonthlyTicketCreations();
    @Query("select month(t.closingDate), COUNT(t) FROM Ticket t where t.closingDate is not null GROUP BY month(t.creationDate)")
    List<Object[]> countMonthlyTicketClosures();
    @Query("SELECT FUNCTION('DATE', t.creationDate), COUNT(t) FROM Ticket t GROUP BY FUNCTION('DATE', t.creationDate) ORDER BY FUNCTION('DATE', t.creationDate)")
    List<Object[]> countDailyTicketsCreations();
    @Query("SELECT FUNCTION('DATE', t.closingDate), COUNT(t) FROM Ticket t WHERE t.closingDate IS NOT NULL GROUP BY FUNCTION('DATE', t.closingDate) ORDER BY FUNCTION('DATE', t.closingDate)")
    List<Object[]> dailyClosures();
    @Query(value = "SELECT DATE_FORMAT(t.closing_date, '%Y-%m') as month, AVG(TIMESTAMPDIFF(DAY, t.creation_date, t.closing_date)) as avg_days FROM ticket t WHERE t.closing_date IS NOT NULL GROUP BY month ORDER BY month", nativeQuery = true)
    List<Object[]> getMonthlyAverageResolutionTimeDays();*/
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = 'OUVERT'")
    Long countOpenTickets();

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = 'EN_COURS'")
    Long countInProgressTickets();

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = 'RÉSOLU'")
    Long countResolvedTickets();

    @Query("SELECT t.functionalUser.division.name, COUNT(t) FROM Ticket t GROUP BY t.functionalUser.division.name")
    List<Object[]> countTicketsByDivision();

    @Query("SELECT t.status, COUNT(t) FROM Ticket t GROUP BY t.status")
    List<Object[]> countTicketsByStatus();

    // --- CORRECTIONS ET AJOUTS (Utilisation de requêtes natives pour de meilleurs formats de date) ---

    // Renvoie "YYYY-MM" au lieu d'un simple numéro de mois
    @Query(value = "SELECT DATE_FORMAT(creation_date, '%Y-%m') AS month, COUNT(id) FROM ticket GROUP BY month ORDER BY month", nativeQuery = true)
    List<Object[]> countMonthlyTicketCreations();

    // Correction du GROUP BY (closing_date au lieu de creation_date)
    @Query(value = "SELECT DATE_FORMAT(closing_date, '%Y-%m') AS month, COUNT(id) FROM ticket WHERE closing_date IS NOT NULL GROUP BY month ORDER BY month", nativeQuery = true)
    List<Object[]> countMonthlyTicketClosures();

    @Query(value = "SELECT DATE(creation_date) AS day, COUNT(id) FROM ticket GROUP BY day ORDER BY day", nativeQuery = true)
    List<Object[]> countDailyTicketsCreations();

    @Query(value = "SELECT DATE(closing_date) AS day, COUNT(id) FROM ticket WHERE closing_date IS NOT NULL GROUP BY day ORDER BY day", nativeQuery = true)
    List<Object[]> countDailyTicketClosures();

    // Correction : TIMESTAMPDIFF(HOUR, ...) au lieu de DAY
    @Query(value = "SELECT DATE_FORMAT(closing_date, '%Y-%m') AS month, AVG(TIMESTAMPDIFF(HOUR, creation_date, closing_date)) FROM ticket WHERE closing_date IS NOT NULL GROUP BY month ORDER BY month", nativeQuery = true)
    List<Object[]> getMonthlyAverageResolutionTimeHours();

    // AJOUT : La requête manquante pour les moyennes journalières
    @Query(value = "SELECT DATE(closing_date) AS day, AVG(TIMESTAMPDIFF(HOUR, creation_date, closing_date)) FROM ticket WHERE closing_date IS NOT NULL GROUP BY day ORDER BY day", nativeQuery = true)
    List<Object[]> getDailyAverageResolutionTimeHours();

}
