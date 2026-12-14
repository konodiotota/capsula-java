package com.alves.capsula.entity;

import java.time.LocalDateTime;

import com.alves.capsula.entity.enums.StatusSolicitacaoEnum;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor 
@Entity
@Table(name = "solicitacao_tecnico")
public class SolicitacaoTecnico {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional= false)
    @JoinColumn(name="usuario_id", nullable=false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusSolicitacaoEnum status;

    @Column(name="data_solicitacao", nullable = false)
    private LocalDateTime dataSolicitacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="administrador_id", nullable = true)
    private Usuario administradorResponsavel;

    @Column(name="data_decisao", nullable = true)
    private LocalDateTime dataDecisao;

}
