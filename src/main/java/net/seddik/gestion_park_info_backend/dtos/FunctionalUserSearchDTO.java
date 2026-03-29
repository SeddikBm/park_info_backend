package net.seddik.gestion_park_info_backend.dtos;

import lombok.Data;
import net.seddik.gestion_park_info_backend.enums.Function;

@Data
public class FunctionalUserSearchDTO {
        private String fullName;
        private String cin;
        private String phone;
        private String email;
        private Function function;
        private String divisionName;

}
