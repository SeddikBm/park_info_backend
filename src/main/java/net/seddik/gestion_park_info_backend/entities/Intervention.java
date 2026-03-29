package net.seddik.gestion_park_info_backend.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Date;
@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder

public class Intervention {
    @Id @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;
    private Date interventionDate;
    @Column(columnDefinition = "TEXT")
    private String description;
    @ManyToOne
    private FunctionalUser functionalUser;
    @ManyToOne
    private Ticket ticket;
}
