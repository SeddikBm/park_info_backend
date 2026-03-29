package net.seddik.gestion_park_info_backend.dtos;

import jakarta.persistence.*;
import lombok.*;
import net.seddik.gestion_park_info_backend.enums.Function;

@Getter @Setter

public class FunctionalUserDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String cin;
    private String phone;
    @Enumerated(EnumType.STRING)
    private Function function;
    private String email;
    private String divisionName;
}
