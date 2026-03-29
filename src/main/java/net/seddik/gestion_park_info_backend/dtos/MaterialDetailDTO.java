package net.seddik.gestion_park_info_backend.dtos;

import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import net.seddik.gestion_park_info_backend.entities.Material;

@Getter
@Setter

public class MaterialDetailDTO {
    private String name;
    private String value;
}
