
package com.alves.capsula.dto.chamado;

import java.time.LocalDateTime;

import com.alves.capsula.entity.enums.StatusChamadoEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class HistoricoChamadoResponseDTO {
    private Long id;

    private Long chamadoId;

    private Long usuarioId;
    private String nomeUsuario;

    private StatusChamadoEnum statusAnterior;
    private StatusChamadoEnum statusNovo;

    private String observacoes;

    private LocalDateTime criadoEm;
    private LocalDateTime concluidoEm;
}
