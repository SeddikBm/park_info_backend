package net.seddik.gestion_park_info_backend.web;

import lombok.AllArgsConstructor;
import net.seddik.gestion_park_info_backend.Service.MaterialService;
import net.seddik.gestion_park_info_backend.dtos.FunctionalUserDTO;
import net.seddik.gestion_park_info_backend.dtos.MaterialDTO;
import net.seddik.gestion_park_info_backend.dtos.MaterialSearchDTO;
import net.seddik.gestion_park_info_backend.dtos.MaterialStatsDTO;
import net.seddik.gestion_park_info_backend.entities.Division;
import net.seddik.gestion_park_info_backend.enums.Function;
import net.seddik.gestion_park_info_backend.enums.HealthStatus;
import net.seddik.gestion_park_info_backend.enums.MaterialCategory;
import net.seddik.gestion_park_info_backend.exception.DivisionNotFoundException;
import net.seddik.gestion_park_info_backend.exception.MaterialNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@RestController
@PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_Administrateur_Stock')")

public class MaterialRestController {
    MaterialService materialService;

    @GetMapping("/materials")
    public Page<MaterialDTO> materials(@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return materialService.getMaterials(pageable);
    }
    @GetMapping("/materials/{id}")
    public MaterialDTO getMaterialDTO(@PathVariable Long id) throws MaterialNotFoundException {
        return materialService.getMaterial(id);
    }
    @PostMapping("/material")
    public MaterialDTO saveMaterial(@RequestBody MaterialDTO materialDTO){
        return materialService.saveMaterial(materialDTO);
    }
    @PutMapping("/material/{id}")
    public MaterialDTO updateMaterial(@PathVariable Long id, @RequestBody MaterialDTO materialDTO) throws DivisionNotFoundException {
        return materialService.updateMaterial(id,materialDTO);
    }
    @DeleteMapping("/material/{id}")
    public void deleteMaterial(@PathVariable Long id){
        materialService.deleteMaterial(id);
    }
    @PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_Responsable_Division','SCOPE_Administrateur_Stock')")
    @PostMapping("/materials/search")
    public Page<MaterialDTO> searchMaterial(@RequestBody MaterialSearchDTO materialSearchDTO,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return materialService.searchMaterials(materialSearchDTO,pageable);
    }

    @PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_Responsable_Division','SCOPE_Administrateur_Stock')")
    @GetMapping("/material/heathStatus")
    public List<String> getMaterialsHealthStatus() {
        return Arrays.stream(HealthStatus.values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_Responsable_Division','SCOPE_Administrateur_Stock')")
    @GetMapping("/material/categories")
    public List<String> getMaterialsCategories() {
        return Arrays.stream(MaterialCategory.values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_Responsable_Division','SCOPE_Administrateur_Stock')")
    @GetMapping("/materials/div")
    public Page<MaterialDTO> getMaterialsByDivisionName(@RequestParam("divisionName") String divisionName,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return materialService.getMaterialsByDivisionName(pageable,divisionName);
    }
    @GetMapping("/materials/stats")
    public MaterialStatsDTO getMaterialStats() {
        return materialService.getMaterialStats();
    }

    @PostMapping("/material/{id}/upload-image")
    public MaterialDTO uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws IOException {

        return materialService.uploadImage(id, file);
    }
    @GetMapping("/material/{category}/attributes")
    public List<String> getAttributeByCategory(@PathVariable String category) {
        return switch (category) {
            case "CENTRAL_UNIT" ->
                    List.of("Brand", "Processor", "RAM", "Hard Drive Type", "Hard Drive Capacity", "Operating System", "Network Card", "Graphics Card");
            case "PROJECTOR" -> List.of("Brand", "Size", "Type", "Resolution");
            case "SCREEN" -> List.of("Brand", "Resolution", "Brightness", "Video Inputs");
            case "UPS" -> List.of("Brand","Power", "Battery Life", "Number of Outlets");
            case "SCANNER" -> List.of("Brand", "Type", "Resolution", "Connectivity");
            case "PRINTER" -> List.of("Brand", "Type", "Color", "Connectivity");
            case "PHOTOCOPIER" -> List.of("Brand","Model", "Color", "Connectivity");
            case "SWITCH" -> List.of("Brand", "Model", "Number of Ports", "PoE");
            case "ROUTER" -> List.of("Brand", "Model", "Number of Ports");
            case "NETWORK_CABLE" -> List.of("Brand","Type", "Length");
            case "MOUSE", "KEYBOARD" -> List.of("Brand", "Type");
            case "USB_DRIVE" -> List.of("Brand", "Capacity");
            default -> List.of();
        };
    }

}
