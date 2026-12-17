package com.alves.capsula.dto.chamado;

import java.time.LocalDateTime;

import com.alves.capsula.entity.enums.PrioridadeEnum;
import com.alves.capsula.entity.enums.StatusChamadoEnum;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChamadoResponseDTO {
    private Long id;
    private String descricao;
    private String endereco;

    private PrioridadeEnum prioridade;
    private StatusChamadoEnum statusChamado;

    private Long solicitanteId;
    private String nomeSolicitante;

    private Long tecnicoId;
    private String nomeTecnico;

    private LocalDateTime criadoEm;
    private LocalDateTime iniciadoEm;
    private LocalDateTime concluidoEm;
}
