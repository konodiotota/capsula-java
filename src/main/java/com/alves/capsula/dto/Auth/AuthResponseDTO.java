package com.alves.capsula.dto.Auth;

import com.alves.capsula.dto.usuario.UsuarioResponseDTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthResponseDTO {
    private String accessToken;
    private String tokenType;
    private Long expiresIn;
    private UsuarioResponseDTO usuario;
}
