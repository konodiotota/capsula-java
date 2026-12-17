package com.alves.capsula.dto.mensagem;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class MensagemResponseDTO {
    private Long id;
    private String remetenteNome;
    private String destinatarioNome;
    private String conteudo;
    private LocalDateTime criadoEm;
}
