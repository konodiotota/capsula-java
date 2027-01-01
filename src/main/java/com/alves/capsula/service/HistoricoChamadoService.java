package com.alves.capsula.service;

import org.springframework.stereotype.Service;

import com.alves.capsula.repository.ChamadoRepository;
import com.alves.capsula.repository.HistoricoChamadoRepository;

import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import com.alves.capsula.dto.chamado.HistoricoChamadoResponseDTO;
import com.alves.capsula.entity.Chamado;
import com.alves.capsula.entity.HistoricoChamado;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.entity.enums.PerfilEnum;
import com.alves.capsula.entity.enums.StatusChamadoEnum;
import com.alves.capsula.exception.AcessoNegadoException;
import com.alves.capsula.exception.RecursoNaoEncontradoException;
import com.alves.capsula.exception.RegraNegocioException;

    @Service
    public class HistoricoChamadoService {
        private final HistoricoChamadoRepository historicoChamadoRepository;
        private final ChamadoRepository chamadoRepository;

        private HistoricoChamadoResponseDTO converterParaDTO(HistoricoChamado historico) {

        HistoricoChamadoResponseDTO dto = new HistoricoChamadoResponseDTO();

        dto.setId(historico.getId());
        dto.setChamadoId(historico.getChamado().getId());
        dto.setUsuarioId(historico.getUsuario().getId());
        dto.setNomeUsuario(historico.getUsuario().getNome());
        dto.setStatusAnterior(historico.getStatusAnterior());
        dto.setStatusNovo(historico.getStatusNovo());
        dto.setObservacoes(historico.getObservacoes());
        dto.setCriadoEm(historico.getCriadoEm());
        dto.setConcluidoEm(historico.getConcluidoEm());

        return dto;
    }

    public HistoricoChamadoService(HistoricoChamadoRepository historicoChamadoRepository, ChamadoRepository chamadoRepository){
        this.historicoChamadoRepository = historicoChamadoRepository;
        this.chamadoRepository = chamadoRepository;
    }
    
    private Usuario validarUsuario(Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null || usuarioLogado.getId() <= 0){
            throw new AcessoNegadoException("Usuario não logado");
        }
        return usuarioLogado;
    }

    public List<HistoricoChamadoResponseDTO> buscarPorChamadoId(Long chamadoId, Usuario usuarioLogado) {
        validarUsuario(usuarioLogado);

        if (chamadoId == null || chamadoId <= 0) {
            throw new RecursoNaoEncontradoException("Chamado inválido");
        }

        Chamado chamado = chamadoRepository.findById(chamadoId)
            .orElseThrow(() ->
                new RecursoNaoEncontradoException("Chamado não encontrado"));
        Long usuarioId = usuarioLogado.getId();
        
        boolean ehAdministrador =usuarioLogado.getPerfil() == PerfilEnum.ADMINISTRADOR;

        boolean ehSolicitante = chamado.getSolicitante() != null && usuarioId.equals(chamado.getSolicitante().getId());

        boolean ehTecnico = chamado.getTecnico() != null && usuarioId.equals(chamado.getTecnico().getId());

        boolean ehTecnicoComAcessoAoPendente = usuarioLogado.getPerfil() == PerfilEnum.TECNICO && chamado.getStatusChamado() == StatusChamadoEnum.PENDENTE;

        if (!ehAdministrador && !ehSolicitante && !ehTecnico && !ehTecnicoComAcessoAoPendente) {
            throw new AcessoNegadoException("Usuario sem permissao para consultar historico");
        }
        return historicoChamadoRepository.findByChamado_Id(chamadoId).stream().map(this::converterParaDTO).toList();
    }

    public List<HistoricoChamadoResponseDTO> listarChamadosStatus(StatusChamadoEnum status, Usuario usuarioLogado){
        if(usuarioLogado == null ||usuarioLogado.getId() == null){
            throw new AcessoNegadoException("Usuario não logado");
        }
        if(usuarioLogado.getPerfil() == PerfilEnum.TECNICO || usuarioLogado.getPerfil() == PerfilEnum.ADMINISTRADOR){
            return historicoChamadoRepository.findByStatusNovo(status).stream().map(this::converterParaDTO).toList();
        }
        throw new AcessoNegadoException("Perfil não autorizado");
    }
    
    public List<HistoricoChamadoResponseDTO> listarMeusChamados(Usuario usuarioLogado){
        if(usuarioLogado == null ||usuarioLogado.getId() == null){
            throw new AcessoNegadoException("Usuario não logado");
        }
        List<HistoricoChamadoResponseDTO> historico= historicoChamadoRepository.findByChamado_Solicitante_Id(usuarioLogado.getId()).stream().map(this::converterParaDTO).toList();
        return historico;
    }
    
    public List<HistoricoChamadoResponseDTO> listarChamadosPorIdEUsuario (Usuario usuarioLogado, Long usuarioId){
        if(usuarioLogado == null ||usuarioLogado.getId() == null){
            throw new AcessoNegadoException("Usuario não logado");
        }
        if (usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR &&
            usuarioLogado.getPerfil() != PerfilEnum.TECNICO) {
            throw new AcessoNegadoException("Perfil não autorizado.");
        }
        return historicoChamadoRepository.findByChamado_Solicitante_Id(usuarioId).stream().map(this::converterParaDTO).toList();
    }

    @Transactional //baiscamente se deu certo commit, se deu errado rollback
    public HistoricoChamadoResponseDTO registrarHistorico(Usuario usuarioLogado, Chamado chamado, StatusChamadoEnum statusAnterior, StatusChamadoEnum statusNovo, String observacao){
        if(usuarioLogado == null ||usuarioLogado.getId() == null){
            throw new AcessoNegadoException("Usuario não logado");
        }
        if(chamado == null || chamado.getId() == null){
            throw new RecursoNaoEncontradoException("Chamado inválido");
        }
        if(statusNovo == null){
            throw new RegraNegocioException("Novo status não informado");
        }
        if(statusAnterior == statusNovo){
            throw new RegraNegocioException("Os dois status não deveriam ser iguais");
        }
        HistoricoChamado historico = new HistoricoChamado();
        historico.setUsuario(usuarioLogado);
        historico.setChamado(chamado);
        historico.setStatusAnterior(statusAnterior);
        historico.setStatusNovo(statusNovo);
        historico.setObservacoes(observacao);
        historico.setCriadoEm(LocalDateTime.now());
        if(chamado.getConcluidoEm() != null){
            historico.setConcluidoEm(chamado.getConcluidoEm());
        }
        historicoChamadoRepository.save(historico);
        return converterParaDTO(historico);
    }
}
