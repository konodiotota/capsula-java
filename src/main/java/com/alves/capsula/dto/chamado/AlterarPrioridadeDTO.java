package com.alves.capsula.dto.chamado;

import com.alves.capsula.entity.enums.PrioridadeEnum;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlterarPrioridadeDTO {
    @NotNull(message = "A prioridade deve ser informada")
    private PrioridadeEnum prioridade;
}
