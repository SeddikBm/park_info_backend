package net.seddik.gestion_park_info_backend.mappers;

import net.seddik.gestion_park_info_backend.dtos.*;
import net.seddik.gestion_park_info_backend.entities.*;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ParkInfoMapperImpl {
    public FunctionalUserDTO fromFunctional(FunctionalUser functionalUser) {
        FunctionalUserDTO functionalUserDTO = new FunctionalUserDTO();
        BeanUtils.copyProperties(functionalUser, functionalUserDTO);
        functionalUserDTO.setDivisionName(functionalUser.getDivision().getName());
        return functionalUserDTO;
    }

    public FunctionalUser fromFunctionalDTO(FunctionalUserDTO functionalUserDTO) {
        FunctionalUser functionalUser = new FunctionalUser();
        BeanUtils.copyProperties(functionalUserDTO, functionalUser);
        return functionalUser;
    }

    public MaterialDTO fromMaterial(Material material) {
        MaterialDTO materialDTO = new MaterialDTO();
        BeanUtils.copyProperties(material,materialDTO);
        List<MaterialDetailDTO> materialDetailDTOS = new ArrayList<>();
        material.getMaterialDetails().forEach((materialDetail)->{
            MaterialDetailDTO materialDetailDTO = new MaterialDetailDTO();
            materialDetailDTO.setName(materialDetail.getName());
            materialDetailDTO.setValue(materialDetail.getValue());
            materialDetailDTOS.add(materialDetailDTO);
        });
        materialDTO.setMaterialDetailDTOS(materialDetailDTOS);
        if(!material.getInStock())
            materialDTO.setDivisionName(material.getDivision().getName());
        return materialDTO;

    }

    public Material fromMaterialDTO(MaterialDTO materialDTO) {
        Material material = new Material();
        BeanUtils.copyProperties(materialDTO,material);
        List<MaterialDetail> materialDetails = new ArrayList<>();
        materialDTO.getMaterialDetailDTOS().forEach(materialDetailDTO->{
            MaterialDetail materialDetail= new MaterialDetail();
            materialDetail.setName(materialDetailDTO.getName());
            materialDetail.setValue(materialDetailDTO.getValue());
            materialDetail.setMaterial(material);
            materialDetails.add(materialDetail);
        });
        material.setMaterialDetails(materialDetails);

        return material;
    }
    public void updateMaterialFromDTO(MaterialDTO materialDTO, Material existingMaterial) {

        if (materialDTO.getImageUrl() != null) {
            existingMaterial.setImageUrl(materialDTO.getImageUrl());
        }
        existingMaterial.setInventoryNumber(materialDTO.getInventoryNumber());
        existingMaterial.setCategory(materialDTO.getCategory());
        existingMaterial.setSerialNumber(materialDTO.getSerialNumber());
        existingMaterial.setAquisitionDate(materialDTO.getAquisitionDate());
        existingMaterial.setWarrantyEndDate(materialDTO.getWarrantyEndDate());
        existingMaterial.setHealthStatus(materialDTO.getHealthStatus());

        if (materialDTO.getMaterialDetailDTOS() != null) {
            existingMaterial.getMaterialDetails().clear();
            materialDTO.getMaterialDetailDTOS().forEach(dto -> {
                MaterialDetail detail = new MaterialDetail();
                detail.setName(dto.getName());
                detail.setValue(dto.getValue());
                detail.setMaterial(existingMaterial);
                existingMaterial.getMaterialDetails().add(detail);
            });
        }
    }
    public AssignmentResponseDTO fromAssignment(Assignment assignment) {
        AssignmentResponseDTO assignmentResponseDTO = new AssignmentResponseDTO();
        assignmentResponseDTO.setId(assignment.getId());
        assignmentResponseDTO.setMaterialCategory(assignment.getMaterial().getCategory());
        assignmentResponseDTO.setInventoryNumber(assignment.getMaterial().getInventoryNumber());
        assignmentResponseDTO.setFullName(assignment.getFunctionalUser().getFirstName() + " " + assignment.getFunctionalUser().getLastName());
        assignmentResponseDTO.setCin(assignment.getFunctionalUser().getCin());
        assignmentResponseDTO.setDivisionName(assignment.getFunctionalUser().getDivision().getName());
        assignmentResponseDTO.setAssignmentDate(assignment.getAssignmentDate());
        assignmentResponseDTO.setReturnDate(assignment.getReturnDate());
        assignmentResponseDTO.setRemarks(assignment.getRemark());
        assignmentResponseDTO.setMaterialType(assignment.getMaterial().getDetailByName("Brand"));
        assignmentResponseDTO.setMaterialType(assignment.getMaterial().getDetailByName("Type"));
        return assignmentResponseDTO;
    }

    public InterventionResponseDTO fromIntervention(Intervention intervention) {
        InterventionResponseDTO interventionResponseDTO = new InterventionResponseDTO();
        BeanUtils.copyProperties(intervention,interventionResponseDTO);
        interventionResponseDTO.setTechnicianFullName(intervention.getFunctionalUser().getFirstName() + " " + intervention.getFunctionalUser().getLastName());
        return interventionResponseDTO;
    }

    public TicketResponseDTO fromTicket(Ticket ticket){
        TicketResponseDTO ticketResponseDTO = new TicketResponseDTO();
        BeanUtils.copyProperties(ticket,ticketResponseDTO);
        ticketResponseDTO.setFunctionalUserFullName(ticket.getFunctionalUser().getFirstName() + " " + ticket.getFunctionalUser().getLastName());
        ticketResponseDTO.setDivisionName(ticket.getFunctionalUser().getDivision().getName());
        if(ticket.getInterventions()!=null){
            List<InterventionResponseDTO> interventionResponseDTOs = new ArrayList<>();
            ticket.getInterventions().forEach(intervention->{
                InterventionResponseDTO interventionResponseDTO = fromIntervention(intervention);
                interventionResponseDTOs.add(interventionResponseDTO);
            });
            ticketResponseDTO.setInterventions(interventionResponseDTOs);
        }
        return ticketResponseDTO;
    }
    public Map<String,Long> toMap(List<Object[]> results){
        return results.stream()
                .collect(Collectors.toMap(
                        r->r[0].toString(),
                        r -> (Long)r[1]
                ));
    }
    public Map<String,Long> toMapWithMonthName(List<Object[]> results){
        return results.stream()
                .collect(Collectors.toMap(
                        r-> Month.of((Integer) r[0]).getDisplayName(TextStyle.FULL, Locale.FRENCH),
                        r -> (Long)r[1]
                ));
    }
  /*  public Map<String,Double> toMapDoubleWithMonthNameAndYear(List<Object[]> results){
        return results.stream()
                .collect(Collectors.toMap(
                        r->{
                            String yearMonthString = (String) r[0];
                            YearMonth yearMonth = YearMonth.parse(yearMonthString);
                            Month month = yearMonth.getMonth();
                            String monthName = month.getDisplayName(TextStyle.FULL, Locale.FRENCH);
                            return monthName + " " + yearMonth.getYear();
                        },
                        r -> (Double)r[1]
                ));
    }*/
  public Map<String, Double> toMapDoubleWithMonthNameAndYear(List<Object[]> results) {
      return results.stream()
              .collect(Collectors.toMap(
                      r -> {
                          String yearMonthString = (String) r[0];
                          YearMonth yearMonth = YearMonth.parse(yearMonthString);
                          Month month = yearMonth.getMonth();
                          String monthName = month.getDisplayName(TextStyle.FULL, Locale.FRENCH);
                          return monthName + " " + yearMonth.getYear();
                      },
                      // CORRECTION ICI : Utilisation de Number et gestion du null
                      r -> r[1] != null ? ((Number) r[1]).doubleValue() : 0.0
              ));
  }
    public Map<String,Long> toMapLongWithMonthNameAndYear(List<Object[]> results){
        return results.stream()
                .collect(Collectors.toMap(
                        r->{
                            String yearMonthString = (String) r[0];
                            YearMonth yearMonth = YearMonth.parse(yearMonthString);
                            Month month = yearMonth.getMonth();
                            String monthName = month.getDisplayName(TextStyle.FULL, Locale.FRENCH);
                            return monthName + " " + yearMonth.getYear();
                        },
                        r -> (Long) r[1]
                ));
    }
    public Map<String, Double> toMapDouble(List<Object[]> results){
        return results.stream()
                .collect(Collectors.toMap(
                        r -> r[0].toString(),
                        r -> ((Number) r[1]).doubleValue() // Number permet d'éviter les erreurs de cast SQL
                ));
    }
}
