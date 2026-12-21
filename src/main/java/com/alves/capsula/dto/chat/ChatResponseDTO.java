package com.alves.capsula.dto.chat;

import java.time.LocalDateTime;

import com.alves.capsula.entity.enums.StatusChamadoEnum;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
public class ChatResponseDTO {
    private Long id;

    private Long chamadoId;
    private StatusChamadoEnum statusChamado;

    private Long solicitanteId;
    private String nomeSolicitante;

    private Long tecnicoResponsavelId;
    private String nomeTecnicoResponsavel;

    private LocalDateTime dataCriacao;
}
