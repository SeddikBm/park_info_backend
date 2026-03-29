package net.seddik.gestion_park_info_backend.dtos;

import lombok.*;

import java.util.List;


@Getter @Setter
public class DivisionDTO {
    private Long id;
    private String nom;
    private List<FunctionalUserDTO> functionalUsers;
    private List<MaterialDTO> materials;
}
