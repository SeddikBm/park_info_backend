package net.seddik.gestion_park_info_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.Date;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
public class Assignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String remark;
    private Date assignmentDate;
    private Date returnDate;
    @ManyToOne
    private Material material;
    @ManyToOne
    private FunctionalUser functionalUser;

}
