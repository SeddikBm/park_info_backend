package net.seddik.gestion_park_info_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import net.seddik.gestion_park_info_backend.enums.TicketStatus;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String subject;
    @Column(columnDefinition = "TEXT")
    private String description;
    private Date creationDate;
    private Date closingDate;
    @Enumerated(EnumType.STRING)
    private TicketStatus status;
    @OneToMany(mappedBy = "ticket")
    private List<Intervention> interventions;
    @ManyToOne
    private FunctionalUser functionalUser;
}
