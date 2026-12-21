package com.alves.capsula.dto.usuario;

import com.alves.capsula.entity.enums.PerfilEnum;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UsuarioResponseDTO {
    private Long id;
    private String nome;
    private String email;
    private PerfilEnum perfil;
}
