package net.seddik.gestion_park_info_backend.Service;

import lombok.extern.slf4j.Slf4j;
import net.seddik.gestion_park_info_backend.dtos.MaterialDTO;
import net.seddik.gestion_park_info_backend.dtos.MaterialSearchDTO;
import net.seddik.gestion_park_info_backend.dtos.MaterialStatsDTO;
import net.seddik.gestion_park_info_backend.entities.Material;
import net.seddik.gestion_park_info_backend.exception.MaterialNotFoundException;
import net.seddik.gestion_park_info_backend.mappers.ParkInfoMapperImpl;
import net.seddik.gestion_park_info_backend.repositories.AssignmentRepository;
import net.seddik.gestion_park_info_backend.repositories.MaterialRepository;
import net.seddik.gestion_park_info_backend.specification.FiltersSpecification;
import net.seddik.gestion_park_info_backend.specification.FiltersSpecificationImpl;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Slf4j
@Transactional


public class MaterialServiceImpl implements MaterialService{

    @Value("${material.upload.dir}")
    private String uploadDir;


    private AssignmentRepository assignmentRepository;
    private MaterialRepository materialRepository;
    private ParkInfoMapperImpl dtoMapper;

    public MaterialServiceImpl(AssignmentRepository assignmentRepository, MaterialRepository materialRepository, ParkInfoMapperImpl dtoMapper) {
        this.assignmentRepository = assignmentRepository;
        this.materialRepository = materialRepository;
        this.dtoMapper = dtoMapper;
    }

    @Override
    public MaterialDTO saveMaterial(MaterialDTO materialDTO) {
        Material material = dtoMapper.fromMaterialDTO(materialDTO);
        material.setDivision(null);
        material.setInStock(true);
        Material savedMaterial = materialRepository.save(material);
        return dtoMapper.fromMaterial(savedMaterial);
    }


    @Override
    public MaterialDTO getMaterial(Long id) throws MaterialNotFoundException {
        log.info("Getting material with id: {}",id);
        Material material = materialRepository.findById(id).orElseThrow(() -> new MaterialNotFoundException("Material Not Found"));
        return dtoMapper.fromMaterial(material);
    }

    @Override
    public Page<MaterialDTO> getMaterials(Pageable pageable) {
        log.info("Getting a paginated list of all materials");
        Page<Material> materialPage = materialRepository.findAll(pageable);
        return materialPage.map(material -> dtoMapper.fromMaterial(material));
    }

    @Override
    public MaterialDTO updateMaterial(Long id, MaterialDTO materialDTO) {
        Material existingMaterial = materialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Material not found"));

        dtoMapper.updateMaterialFromDTO(materialDTO, existingMaterial);

        existingMaterial.setDivision(null);
        existingMaterial.setInStock(true);

        Material savedMaterial = materialRepository.save(existingMaterial);
        return dtoMapper.fromMaterial(savedMaterial);
    }

    @Override
    public void deleteMaterial(Long id) {
        log.info("Deleting material with id: {}",id);
        materialRepository.deleteById(id);
    }

    @Override
    public MaterialStatsDTO getMaterialStats() {
        MaterialStatsDTO materialStatsDTO = new MaterialStatsDTO();
        materialStatsDTO.setTotalInStock(materialRepository.countMaterialInStock());
        materialStatsDTO.setCountMaterial(materialRepository.countAllMaterial());
        materialStatsDTO.setCountAffectedMaterial(materialRepository.countAffectedMaterial());
        materialStatsDTO.setDistributionByDivision(dtoMapper.toMap(materialRepository.countByDivision()));
        materialStatsDTO.setDistributionByCategory(dtoMapper.toMap(materialRepository.countByCategory()));
        materialStatsDTO.setDistributionByHealthStatus(dtoMapper.toMap(materialRepository.countByHealthStatus()));
        materialStatsDTO.setMonthlyAssignment(dtoMapper.toMapLongWithMonthNameAndYear(assignmentRepository.countAssignmentByMonth()));
        materialStatsDTO.setMonthlyReturnAssignment(dtoMapper.toMapLongWithMonthNameAndYear(assignmentRepository.countReturnByMonth()));
        materialStatsDTO.setDailyAssignment(dtoMapper.toMap(assignmentRepository.countAssignmentByDay()));
        materialStatsDTO.setDailyReturnAssignment(dtoMapper.toMap(assignmentRepository.countReturnByDay()));

        return materialStatsDTO;
    }

    @Override
    public Page<MaterialDTO> searchMaterials(MaterialSearchDTO materialSearchDTO, Pageable pageable) {
        FiltersSpecification filtersSpecification = new  FiltersSpecificationImpl();
        Specification<Material> specification= filtersSpecification.materialSpecification(materialSearchDTO);
        Page<Material> pageMaterials = materialRepository.findAll(specification,pageable);
        return pageMaterials.map(material -> dtoMapper.fromMaterial(material));
    }

    @Override
    public Page<MaterialDTO> getMaterialsByDivisionName(Pageable pageable, String divisionName) {
        Page<Material> materials =  materialRepository.findAllByDivisionName(pageable,divisionName);
        return materials.map(material -> dtoMapper.fromMaterial(material));
    }

    @Override
    public MaterialDTO uploadImage(Long id, MultipartFile file) throws IOException {

        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Material not found"));

        // 1. Créer dossier si inexistant
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        // 2. Nom unique sécurisé
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

        // 3. Sauvegarde fichier
        Path path = Paths.get(uploadDir, fileName);
        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

        // 4. URL publique
        String imageUrl = fileName;
        material.setImageUrl(imageUrl);

        materialRepository.save(material);

        return dtoMapper.fromMaterial(material);
    }
}

