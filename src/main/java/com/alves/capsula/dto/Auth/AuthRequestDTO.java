package com.alves.capsula.dto.Auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthRequestDTO {
    
    @NotBlank(message = "O email é obrigatorio")
    @Email(message = "Informe um email válido")
    private String email;

    @NotBlank(message = "A senha é obrigatoria")
    private String senha;
}
