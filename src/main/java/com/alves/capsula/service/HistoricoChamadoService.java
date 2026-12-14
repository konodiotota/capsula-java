package com.alves.capsula.service;

import org.springframework.stereotype.Service;

import com.alves.capsula.repository.ChamadoRepository;
import com.alves.capsula.repository.HistoricoChamadoRepository;

import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import com.alves.capsula.entity.Chamado;
import com.alves.capsula.entity.HistoricoChamado;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.entity.enums.PerfilEnum;
import com.alves.capsula.entity.enums.StatusChamadoEnum;

@Service
public class HistoricoChamadoService {
    private final HistoricoChamadoRepository historicoChamadoRepository;
    private final ChamadoRepository chamadoRepository;

    public HistoricoChamadoService(HistoricoChamadoRepository historicoChamadoRepository, ChamadoRepository chamadoRepository){
        this.historicoChamadoRepository = historicoChamadoRepository;
        this.chamadoRepository = chamadoRepository;
    }
    private Usuario validarUsuario(Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null || usuarioLogado.getId() <= 0){
            throw new IllegalAccessError("Usuario não logado");
        }
        return usuarioLogado;
    }

    public List<HistoricoChamado> buscarPorChamadoId(Long chamadoId, Usuario usuarioLogado) {
        validarUsuario(usuarioLogado);

        if (chamadoId == null || chamadoId <= 0) {
            throw new IllegalArgumentException("Chamado inválido");
        }

        Chamado chamado = chamadoRepository.findById(chamadoId)
            .orElseThrow(() ->
                new IllegalArgumentException("Chamado não encontrado"));
        Long usuarioId = usuarioLogado.getId();
        boolean ehAdministrador =
            usuarioLogado.getPerfil() == PerfilEnum.ADMINISTRADOR;
        boolean ehSolicitante =
            usuarioId.equals(chamado.getSolicitante().getId());
        boolean ehTecnico =
            chamado.getTecnico() != null
            && usuarioId.equals(chamado.getTecnico().getId());
        if (!ehAdministrador && !ehSolicitante && !ehTecnico) {
            throw new SecurityException("Usuario sem permissao para consultar historico");
        }
        return historicoChamadoRepository.findByChamado_Id(chamadoId);
    }

    public List<HistoricoChamado> listarChamadosStatus(StatusChamadoEnum status, Usuario usuarioLogado){
        if(usuarioLogado == null ||usuarioLogado.getId() == null){
            throw new SecurityException("Usuario não logado");
        }
        if(usuarioLogado.getPerfil() == PerfilEnum.TECNICO || usuarioLogado.getPerfil() == PerfilEnum.ADMINISTRADOR){
            return historicoChamadoRepository.findByStatusNovo(status);
        }
        throw new SecurityException("Perfil não autorizado");
    }
    
    public List<HistoricoChamado> listarMeusChamados(Usuario usuarioLogado){
        if(usuarioLogado == null ||usuarioLogado.getId() == null){
            throw new SecurityException("Usuario não logado");
        }
        List<HistoricoChamado> historico= historicoChamadoRepository.findByChamado_Solicitante_Id(usuarioLogado.getId());
        if (historico.isEmpty()){
            throw new RuntimeException("Nenhum chamado encontrado");
        } 
        return historico;
    }
    
    public List<HistoricoChamado> listarChamadosPorIdEUsuario (Usuario usuarioLogado, Long usuarioId){
        if(usuarioLogado == null ||usuarioLogado.getId() == null){
            throw new SecurityException("Usuario não logado");
        }
        if (usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR &&
            usuarioLogado.getPerfil() != PerfilEnum.TECNICO) {
            throw new SecurityException("Perfil não autorizado.");
        }
        return historicoChamadoRepository.findByChamado_Solicitante_Id(usuarioId);
    }

    @Transactional //baiscamente se deu certo commit, se deu errado rollback
    public HistoricoChamado registrarHistorico(Usuario usuarioLogado, Chamado chamado, StatusChamadoEnum statusAnterior, StatusChamadoEnum statusNovo, String observacao){
        if(usuarioLogado == null ||usuarioLogado.getId() == null){
            throw new SecurityException("Usuario não logado");
        }
        if(chamado == null || chamado.getId() == null){
            throw new IllegalArgumentException("Chamado inválido");
        }
        if(statusNovo == null){
            throw new IllegalArgumentException("Novo status não informado");
        }
        if(statusAnterior == statusNovo){
            throw new IllegalArgumentException("Os dois status não deveriam ser iguais");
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
        return historicoChamadoRepository.save(historico);
    }
}
