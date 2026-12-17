package com.alves.capsula.dto.mensagem;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class MensagemRequestDTO {
    @NotBlank(message = "Mensagem não pode ser em branco")
    @Size(max = 5000, message = "Maximo de 5000 caracteres na mensagem")
    private String conteudo;
}
