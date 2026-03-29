package net.seddik.gestion_park_info_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import net.seddik.gestion_park_info_backend.enums.Function;

import java.util.List;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor

public class FunctionalUser {
    @Id @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    private String cin;
    private String phone;
    @Enumerated(EnumType.STRING)
    private Function function;
    @Column(unique = true)
    private String email;
    private String password;
    private boolean enabled;
    @ManyToOne
    private Division division;
    @OneToMany(mappedBy = "functionalUser")
    private List<Assignment> assignments;
    @OneToMany(mappedBy = "functionalUser")
    private List<Intervention> interventions;
    @OneToMany(mappedBy = "functionalUser")
    private List<Ticket> tickets;

}
