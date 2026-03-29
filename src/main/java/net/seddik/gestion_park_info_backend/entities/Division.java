package net.seddik.gestion_park_info_backend.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
public class Division {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @OneToMany(mappedBy = "division")
    private List<FunctionalUser> functionalUsers;
    @OneToMany(mappedBy = "division")
    private List<Material> materials;
}
