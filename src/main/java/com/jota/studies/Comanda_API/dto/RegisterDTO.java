package com.jota.studies.Comanda_API.dto;

import com.jota.studies.Comanda_API.entity.enumerated.UserRole;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterDTO {
    private String username;
    private String senha;
    private UserRole role;
}
