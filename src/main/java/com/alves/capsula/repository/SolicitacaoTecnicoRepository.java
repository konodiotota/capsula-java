package com.alves.capsula.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alves.capsula.entity.SolicitacaoTecnico;
import com.alves.capsula.entity.enums.StatusSolicitacaoEnum;

public interface SolicitacaoTecnicoRepository 
    extends JpaRepository<SolicitacaoTecnico,Long>{
        boolean existsByUsuario_IdAndStatus(
            Long usuario_id,
            StatusSolicitacaoEnum status
        );

        List<SolicitacaoTecnico> findByUsuario_idAndStatus(
            Long usuario_id,
            StatusSolicitacaoEnum status
        );
        List<SolicitacaoTecnico> findByStatusOrderByDataSolicitacaoAsc(StatusSolicitacaoEnum status);
    }
