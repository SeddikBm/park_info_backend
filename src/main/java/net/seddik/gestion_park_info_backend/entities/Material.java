package net.seddik.gestion_park_info_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import net.seddik.gestion_park_info_backend.enums.HealthStatus;
import net.seddik.gestion_park_info_backend.enums.MaterialCategory;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Entity
@Getter @Setter @AllArgsConstructor @NoArgsConstructor
public class Material {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String inventoryNumber;
    @Enumerated(EnumType.STRING)
    private MaterialCategory category;
    private String serialNumber;
    private Date aquisitionDate;
    private Date warrantyEndDate;
    private Boolean inStock = true;
    private String imageUrl;
    @ManyToOne
    private Division division;
    @Enumerated(EnumType.STRING)
    private HealthStatus healthStatus;
    @OneToMany(mappedBy = "material", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Assignment> assignments;
    @OneToMany(mappedBy = "material" , cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialDetail> materialDetails;

    public String getDetailByName(String name){
        return materialDetails.stream()
                .filter(materialDetail -> materialDetail.getName().equalsIgnoreCase(name))
                .map(MaterialDetail::getValue)
                .findFirst()
                .orElse("N/A");
    }
}
