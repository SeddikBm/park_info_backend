package net.seddik.gestion_park_info_backend.dtos;

import lombok.*;


@Getter @Setter
public class AssignmentRequestDTO {
    private Long materialId;
    private Long FunctionalUserId;
    private String remarks;
}
