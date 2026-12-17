package com.alves.capsula.dto.chamado;

import java.time.LocalDateTime;

import com.alves.capsula.entity.enums.StatusSolicitacaoEnum;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SolicitacaoTecnicoResponseDTO {
    private Long id;
    private Long usuarioId;
    private String nomeUsuario;
    private StatusSolicitacaoEnum status;
    private LocalDateTime dataSolicitacao;
    private Long administradorResponsavelId;
    private String nomeAdministradorResponsavel;
}
