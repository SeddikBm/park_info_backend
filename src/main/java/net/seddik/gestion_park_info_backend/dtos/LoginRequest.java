package net.seddik.gestion_park_info_backend.dtos;

import lombok.Data;

@Data

public class LoginRequest {
    private String email;
    private String password;
}
