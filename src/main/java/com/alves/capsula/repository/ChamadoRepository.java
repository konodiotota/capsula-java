package com.alves.capsula.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alves.capsula.entity.Chamado;
import com.alves.capsula.entity.enums.StatusChamadoEnum;

public interface ChamadoRepository
    extends JpaRepository <Chamado, Long>{
        List<Chamado> findBySolicitante_id(Long usuario_id);

        List<Chamado> findBySolicitante_idAndStatusChamado(
            Long usuario_id,
            StatusChamadoEnum statusChamado
        );
        
        List<Chamado> findByStatusChamado(StatusChamadoEnum status);

        List<Chamado> findBySolicitante_IdOrderByCriadoEmDesc(Long solicitanteId);
    
        Optional<Chamado> findBySolicitante_IdAndId(Long solicitanteId, Long chamadoId);
    
        List<Chamado> findAllByOrderByCriadoEmDesc();
    }