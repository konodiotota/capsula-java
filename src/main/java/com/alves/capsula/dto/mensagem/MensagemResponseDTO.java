package com.alves.capsula.dto.mensagem;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class MensagemResponseDTO {
    private Long id;

    private Long chatId;

    private Long remetenteId;
    private String remetenteNome;

    private Long destinatarioId;
    private String destinatarioNome;

    private String conteudo;
    
    private LocalDateTime criadoEm;
}
