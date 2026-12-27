package com.alves.capsula.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.alves.capsula.dto.chamado.SolicitacaoTecnicoResponseDTO;
import com.alves.capsula.entity.SolicitacaoTecnico;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.entity.enums.PerfilEnum;
import com.alves.capsula.entity.enums.StatusSolicitacaoEnum;
import com.alves.capsula.exception.RecursoNaoEncontradoException;
import com.alves.capsula.exception.RegraNegocioException;
import com.alves.capsula.repository.SolicitacaoTecnicoRepository;

import org.springframework.transaction.annotation.Transactional;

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
            throw new RegraNegocioException("Voce ja possui permissao para atuar no sistema");
        }
    }
    
    private boolean validarSolicitacaoPendente(Usuario usuarioLogado){
        boolean existeSolicitacao = solicitacaoTecnicoRepository.existsByUsuario_IdAndStatus(usuarioLogado.getId(), StatusSolicitacaoEnum.PENDENTE);
        return  existeSolicitacao;
    }
    
    private void validarPerfilAdministrador(Usuario usuarioLogado){
        if(usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR){
            throw new IllegalAccessError("Usuario Sem permissao");
        }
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

    //solicitarAcessoTecnico, listarSolicitacoesPendentes, listarTodasSolicitacoes, aprovarSolicitacao, rejeitarSolicitacao, buscarSolicitacaoPorId 
    @Transactional
    public SolicitacaoTecnicoResponseDTO solicitarAcessoTecnico(Usuario usuarioLogado){
    validarUsuario(usuarioLogado);
    verificarPerfilUsuario(usuarioLogado);
    boolean solicitacaoPendente = validarSolicitacaoPendente(usuarioLogado);
    if(solicitacaoPendente){
            throw new RegraNegocioException("Voce ja possui uma solicitacao");
    }

    SolicitacaoTecnico solicitacao = new SolicitacaoTecnico();
    solicitacao.setUsuario(usuarioLogado);
    solicitacao.setStatus(StatusSolicitacaoEnum.PENDENTE);
    solicitacao.setDataSolicitacao(LocalDateTime.now());

    SolicitacaoTecnico solicitacaoSalva = solicitacaoTecnicoRepository.save(solicitacao);
    return converterParaDTO(solicitacaoSalva);
}
    
    @Transactional(readOnly = true)
    public List<SolicitacaoTecnicoResponseDTO> listarSolicitacoesPendentes(Usuario usuarioLogado){
        validarUsuario(usuarioLogado);
        validarPerfilAdministrador(usuarioLogado);
        return solicitacaoTecnicoRepository.findByStatusOrderByDataSolicitacaoAsc(StatusSolicitacaoEnum.PENDENTE).stream().map(this::converterParaDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoTecnicoResponseDTO> listarTodasSolicitacoes(Usuario usuarioLogado){
        validarUsuario(usuarioLogado);
        validarPerfilAdministrador(usuarioLogado);
        return solicitacaoTecnicoRepository.findAll().stream().map(this::converterParaDTO).toList();
    }

    @Transactional
    public SolicitacaoTecnicoResponseDTO aprovarSolicitacao(Long solicitacaoId, Usuario usuarioLogado){
        validarUsuario(usuarioLogado);
        validarPerfilAdministrador(usuarioLogado);

        SolicitacaoTecnico solicitacao = solicitacaoTecnicoRepository.findById(solicitacaoId).orElseThrow(() -> new RecursoNaoEncontradoException("Solicitacao não encontrada"));

        if(solicitacao.getStatus() != StatusSolicitacaoEnum.PENDENTE){
            throw new RegraNegocioException("Essa solicitação não esta pendente");
        }

        Usuario usuarioSolicitante = solicitacao.getUsuario();
        usuarioSolicitante.setPerfil(PerfilEnum.TECNICO);

        solicitacao.setStatus(StatusSolicitacaoEnum.APROVADO);
        solicitacao.setAdministradorResponsavel(usuarioLogado);
        solicitacao.setDataDecisao(LocalDateTime.now());

        return converterParaDTO(solicitacao);
    }
}