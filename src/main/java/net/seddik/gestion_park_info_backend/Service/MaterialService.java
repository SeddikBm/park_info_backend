package net.seddik.gestion_park_info_backend.Service;

import net.seddik.gestion_park_info_backend.dtos.MaterialDTO;
import net.seddik.gestion_park_info_backend.dtos.MaterialSearchDTO;
import net.seddik.gestion_park_info_backend.dtos.MaterialStatsDTO;
import net.seddik.gestion_park_info_backend.exception.MaterialNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface MaterialService {
    MaterialDTO saveMaterial(MaterialDTO materialDTO);
    MaterialDTO getMaterial(Long id) throws MaterialNotFoundException;
    Page<MaterialDTO> getMaterials(Pageable pageable);
    MaterialDTO updateMaterial(Long id,MaterialDTO materialDTO);
    void deleteMaterial(Long id);
    MaterialStatsDTO getMaterialStats();
    Page<MaterialDTO> searchMaterials(MaterialSearchDTO materialSearchDTO, Pageable pageable);
    Page<MaterialDTO> getMaterialsByDivisionName(Pageable pageable, String divisionName);
    MaterialDTO uploadImage(Long id, MultipartFile file) throws IOException;
}
