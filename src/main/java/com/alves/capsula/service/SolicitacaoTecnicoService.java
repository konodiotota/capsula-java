package com.alves.capsula.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.alves.capsula.entity.SolicitacaoTecnico;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.entity.enums.PerfilEnum;
import com.alves.capsula.entity.enums.StatusSolicitacaoEnum;
import com.alves.capsula.model.dto.SolicitacaoTecnicoResponseDTO;
import com.alves.capsula.repository.SolicitacaoTecnicoRepository;

@Service
public class SolicitacaoTecnicoService {
    private final SolicitacaoTecnicoRepository solicitacaoTecnicoRepository;

    public SolicitacaoTecnicoService(SolicitacaoTecnicoRepository solicitacaoTecnicoRepository){
        this.solicitacaoTecnicoRepository = solicitacaoTecnicoRepository;
    }
    private Usuario validarUsuario(Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null || usuarioLogado.getId() <= 0){
            throw new IllegalAccessError("Usuario não logado");
        }
        return usuarioLogado;
    }
    
    private void verificarPerfilUsuario(Usuario usuariologado){
        if(usuariologado.getPerfil() == PerfilEnum.ADMINISTRADOR || usuariologado.getPerfil() == PerfilEnum.TECNICO){
            throw new IllegalArgumentException("Voce ja possui permissao para atuar no sistema");
        }
    }
    
    private void validarSolicitacaoPendente(Usuario usuarioLogado){
        boolean existeSolicitacao = solicitacaoTecnicoRepository.existsByUsuario_IdAndStatus(usuarioLogado.getId(), StatusSolicitacaoEnum.PENDENTE);

        if(existeSolicitacao){
            throw new IllegalArgumentException("Voce ja possui uma solicitacao");
        }
    }
    
    private void validarPerfilAdministrador(Usuario usuarioLogado){
        if(usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR){
            throw new IllegalAccessError("Usuario Sem permissao");
        }
    }
    
    //solicitarAcessoTecnico, listarSolicitacoesPendentes, listarTodasSolicitacoes, aprovarSolicitacao, rejeitarSolicitacao, buscarSolicitacaoPorId 
    public SolicitacaoTecnico solicitarAcessoTecnico(Usuario usuarioLogado){
    validarUsuario(usuarioLogado);
    verificarPerfilUsuario(usuarioLogado);
    validarSolicitacaoPendente(usuarioLogado);

    SolicitacaoTecnico solicitacao = new SolicitacaoTecnico();
    solicitacao.setUsuario(usuarioLogado);
    solicitacao.setStatus(StatusSolicitacaoEnum.PENDENTE);
    solicitacao.setDataSolicitacao(LocalDateTime.now());

    return solicitacaoTecnicoRepository.save(solicitacao);
}
    public List<SolicitacaoTecnico> listarSolicitacoesPendentes(Usuario usuarioLogado){
        validarUsuario(usuarioLogado);
        validarPerfilAdministrador(usuarioLogado);
        return solicitacaoTecnicoRepository.findByStatusOrderByDataSolicitacaoAsc(StatusSolicitacaoEnum.PENDENTE);
    }

    public SolicitacaoTecnicoResponseDTO converterParaDTO(SolicitacaoTecnico solicitacao){
        SolicitacaoTecnicoResponseDTO dto =new SolicitacaoTecnicoResponseDTO();

        dto.setId(solicitacao.getId());
        dto.setUsuarioId(solicitacao.getUsuario().getId());
        dto.setNomeUsuario(solicitacao.getUsuario().getNome());
        dto.setStatus(solicitacao.getStatus());
        dto.setDataSolicitacao(solicitacao.getDataSolicitacao());
        if(solicitacao.getAdministradorResponsavel() != null){
            dto.setAdministradorResponsavelId(solicitacao.getAdministradorResponsavel().getId());
            dto.setNomeAdministradorResponsavel(solicitacao.getAdministradorResponsavel().getNome());
        }
        return dto;
    }

    public List<SolicitacaoTecnicoResponseDTO> listarTodasSolicitacoes(Usuario usuarioLogado){
        validarUsuario(usuarioLogado);
        validarPerfilAdministrador(usuarioLogado);
        return solicitacaoTecnicoRepository.findAll().stream().map(this::converterParaDTO).toList();
    }
}