package com.alves.capsula.service;

import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.alves.capsula.dto.chamado.ChamadoRequestDTO;
import com.alves.capsula.dto.chamado.ChamadoResponseDTO;
import com.alves.capsula.entity.Chamado;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.entity.enums.PerfilEnum;
import com.alves.capsula.entity.enums.PrioridadeEnum;
import com.alves.capsula.entity.enums.StatusChamadoEnum;
import com.alves.capsula.exception.AcessoNegadoException;
import com.alves.capsula.exception.RecursoNaoEncontradoException;
import com.alves.capsula.exception.RegraNegocioException;
import com.alves.capsula.repository.ChamadoRepository;

import org.springframework.transaction.annotation.Transactional;

@Service 
public class ChamadoService {
    //item 2. Perfis e permissões documentação
    private final ChamadoRepository chamadoRepository;
    private final HistoricoChamadoService historicoChamadoService;
    private final ChatService chatService;

    public ChamadoService(ChamadoRepository chamadoRepository, HistoricoChamadoService historicoChamadoService, ChatService chatService){
        this.chamadoRepository = chamadoRepository; 
        this.historicoChamadoService = historicoChamadoService;
        this.chatService = chatService;
    }

    private Usuario validarUsuario(Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null || usuarioLogado.getId() <= 0){
            throw new AccessDeniedException("Usuario não logado");
        }
        return usuarioLogado;
    }

    private ChamadoResponseDTO converterParaDTO(Chamado chamado) {

    ChamadoResponseDTO dto = new ChamadoResponseDTO();

    dto.setId(chamado.getId());
    dto.setDescricao(chamado.getDescricao());
    dto.setEndereco(chamado.getEndereco());
    dto.setPrioridade(chamado.getPrioridade());
    dto.setStatusChamado(chamado.getStatusChamado());

    dto.setSolicitanteId(chamado.getSolicitante().getId());
    dto.setNomeSolicitante(chamado.getSolicitante().getNome());

    if (chamado.getTecnico() != null) {
        dto.setTecnicoId(chamado.getTecnico().getId());
        dto.setNomeTecnico(chamado.getTecnico().getNome());
    }

    dto.setCriadoEm(chamado.getCriadoEm());
    dto.setIniciadoEm(chamado.getIniciadoEm());
    dto.setConcluidoEm(chamado.getConcluidoEm());

    return dto;
}

    //Necessario entender sobre SLA (Service Level Agreement), tempo maximo para atendimento
    public ChamadoResponseDTO criarChamado(ChamadoRequestDTO dados, Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null){
            throw new AccessDeniedException("Usuario não logado");
        }
        Chamado chamado = new Chamado();
        chamado.setCriadoEm(LocalDateTime.now());
        chamado.setDescricao(dados.getDescricao());
        chamado.setEndereco(dados.getEndereco());
        chamado.setPrioridade(PrioridadeEnum.BAIXA);
        chamado.setSolicitante(usuarioLogado);
        chamado.setStatusChamado(StatusChamadoEnum.PENDENTE);
        Chamado chamadoSalvo = chamadoRepository.save(chamado);

        return converterParaDTO(chamadoSalvo);
    }
    //Interessante criar um chat entre cliente e tecnico para resolver o chamado, podendo ser presencial ou remoto

    public List<ChamadoResponseDTO> verChamadosDisponiveis(Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null || usuarioLogado.getId() <= 0){
            throw new AccessDeniedException("Usuario não logado");
        }
        if(usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR &&
            usuarioLogado.getPerfil() != PerfilEnum.TECNICO){
        throw new SecurityException("Usuario sem permissões");
        }
    return chamadoRepository.findByStatusChamado(StatusChamadoEnum.PENDENTE).stream().map(this::converterParaDTO).toList();
    }

    @Transactional 
    public ChamadoResponseDTO aceitarChamado(Long chamadoId, Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null){
            throw new AccessDeniedException("Usuario não logado");
        }
        if(usuarioLogado.getPerfil() != PerfilEnum.TECNICO && 
        usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR) {
            throw new SecurityException("Usuario sem permissões");
        }
        Chamado chamado = chamadoRepository.findById(chamadoId).orElseThrow(() -> new RecursoNaoEncontradoException("Esse chamado não esta disponivel"));
        if(chamado.getStatusChamado() != StatusChamadoEnum.PENDENTE){
            throw new RegraNegocioException("Este chamado não esta mais disponivel");
        }
        StatusChamadoEnum statusAnterior = chamado.getStatusChamado();
        chamado.setTecnico(usuarioLogado);
        chamado.setIniciadoEm(LocalDateTime.now());
        chamado.setStatusChamado(StatusChamadoEnum.ACEITO);

        chatService.criarChat(chamadoId, usuarioLogado);

        historicoChamadoService.registrarHistorico(usuarioLogado, chamado, statusAnterior, StatusChamadoEnum.ACEITO, "Chamado aceito");

        chamadoRepository.save(chamado);
        return converterParaDTO(chamado);
    }
    
    @Transactional 
    public ChamadoResponseDTO iniciarDeslocamento(Long chamadoId, Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null){
            throw new AccessDeniedException("Usuario não logado");
        }
        if(usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR &&
        usuarioLogado.getPerfil() != PerfilEnum.TECNICO) {
            throw new SecurityException("Usuario sem permissões");
        }

        Chamado chamado = chamadoRepository.findById(chamadoId).orElseThrow(() -> new RecursoNaoEncontradoException("Esse chamado não esta disponivel"));

        if(chamado.getTecnico() == null || !chamado.getTecnico().getId().equals(usuarioLogado.getId())){
            throw new SecurityException("Você não é o tecnico responsavel pelo chamado");
        }

        if(chamado.getStatusChamado() != StatusChamadoEnum.ACEITO){
            throw new RegraNegocioException("O chamado não esta no status aceito");
        }
        StatusChamadoEnum statusAnterior = chamado.getStatusChamado();
        chamado.setStatusChamado(StatusChamadoEnum.ACAMINHO);
        chamadoRepository.save(chamado);
        historicoChamadoService.registrarHistorico(usuarioLogado, chamado, statusAnterior, StatusChamadoEnum.ACAMINHO, "Tecnico em deslocamento");
        return converterParaDTO(chamado);
    }

    @Transactional
    public ChamadoResponseDTO iniciarAtendimento(Long chamadoId, Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null){
            throw new AccessDeniedException("Usuario não logado");
        }
        if(usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR &&
        usuarioLogado.getPerfil() != PerfilEnum.TECNICO) {
            throw new SecurityException("Usuario sem permissões");
        }

        Chamado chamado = chamadoRepository.findById(chamadoId).orElseThrow(() -> new RecursoNaoEncontradoException("Esse chamado não esta disponivel"));

        if(chamado.getTecnico() == null || !chamado.getTecnico().getId().equals(usuarioLogado.getId())){
            throw new SecurityException("Você não é o tecnico responsavel pelo chamado");
        }

        if(chamado.getStatusChamado() != StatusChamadoEnum.ACAMINHO){
            throw new RegraNegocioException("O chamado não esta no status acaminho");
        }
        StatusChamadoEnum statusAnterior = chamado.getStatusChamado();
        chamado.setStatusChamado(StatusChamadoEnum.ATENDIMENTO);
        chamadoRepository.save(chamado);
        historicoChamadoService.registrarHistorico(usuarioLogado, chamado, statusAnterior, StatusChamadoEnum.ATENDIMENTO, "Chamado em atendimento");
        return converterParaDTO(chamado);
    }

    @Transactional 
    public ChamadoResponseDTO finalizarAtendimento(Long chamadoId, Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null){
            throw new AccessDeniedException("Usuario não logado");
        }
        if(usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR &&
        usuarioLogado.getPerfil() != PerfilEnum.TECNICO) {
            throw new AcessoNegadoException("Usuario sem permissões");
        }

        Chamado chamado = chamadoRepository.findById(chamadoId).orElseThrow(() -> new RecursoNaoEncontradoException("Esse chamado não esta disponivel"));

        if(chamado.getTecnico() == null || !chamado.getTecnico().getId().equals(usuarioLogado.getId())){
            throw new AcessoNegadoException("Você não é o tecnico responsavel pelo chamado");
        }

        if(chamado.getStatusChamado() != StatusChamadoEnum.ATENDIMENTO){
            throw new RegraNegocioException("O chamado não esta no status atendimento");
        }
        StatusChamadoEnum statusAnterior = chamado.getStatusChamado();
        chamado.setConcluidoEm(LocalDateTime.now());
        chamado.setStatusChamado(StatusChamadoEnum.FINALIZADO);
        historicoChamadoService.registrarHistorico(usuarioLogado, chamado, statusAnterior, StatusChamadoEnum.FINALIZADO, "Atendimento finalizado");
        
        chamadoRepository.save(chamado);
        
        return converterParaDTO(chamado);
    }

    @Transactional
    public ChamadoResponseDTO cancelarChamado(Long chamadoId, Usuario usuarioLogado){
        Chamado chamado = chamadoRepository.findById(chamadoId).orElseThrow(() -> new RegraNegocioException("Esse chamado não esta disponivel"));
        if(usuarioLogado == null || usuarioLogado.getId() == null){
            throw new AccessDeniedException("Usuario não logado");
        }
        if(!chamado.getSolicitante().getId().equals(usuarioLogado.getId())){
            throw new SecurityException("Você não é o dono do chamado");
        }
        if(chamado.getStatusChamado() != StatusChamadoEnum.PENDENTE){
            throw new IllegalArgumentException("Apenas chamados pendentes podem ser cancelados");
        }
        StatusChamadoEnum statusAnterior = chamado.getStatusChamado();
        chamado.setStatusChamado(StatusChamadoEnum.CANCELADO);
        chamado.setConcluidoEm(LocalDateTime.now());

        chamadoRepository.save(chamado);
        historicoChamadoService.registrarHistorico(usuarioLogado, chamado, statusAnterior, StatusChamadoEnum.CANCELADO, "Chamado cancelado pelo solicitante");
        
        return converterParaDTO(chamado);
    }

    @Transactional
    public ChamadoResponseDTO mudarPrioridadeChamado(Long chamadoId, Usuario usuarioLogado, PrioridadeEnum novaPrioridade){
        if(usuarioLogado == null || usuarioLogado.getId() == null){
            throw new AccessDeniedException("Usuario não logado");
        }
        if(usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR){
            throw new AcessoNegadoException("Usuario sem acesso a este recurso");
        }
        Chamado chamado = chamadoRepository.findById(chamadoId).orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado"));
        PrioridadeEnum prioridadeAnterior = chamado.getPrioridade();

        if(prioridadeAnterior == novaPrioridade){
            throw new RegraNegocioException("O chamado já possui essa prioridade");
        }
        chamado.setPrioridade(novaPrioridade);

        chamadoRepository.save(chamado);

        return converterParaDTO(chamado);
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponseDTO> meusChamados(Usuario usuarioLogado){
        validarUsuario(usuarioLogado);
        List<Chamado> chamados= chamadoRepository.findBySolicitante_IdOrderByCriadoEmDesc(usuarioLogado.getId());

        return chamados.stream().map(this::converterParaDTO).toList();
        
    }

    @Transactional(readOnly = true)
    public ChamadoResponseDTO meuChamado(Usuario usuarioLogado, Long chamadoId){
        validarUsuario(usuarioLogado);
        Chamado chamado = chamadoRepository.findBySolicitante_IdAndId(usuarioLogado.getId(), chamadoId).orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado"));
        
        return converterParaDTO(chamado);
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponseDTO> listarTodosChamados(Usuario usuarioLogado) {
        validarUsuario(usuarioLogado);

        if (usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR) {
            throw new AcessoNegadoException(
                "Apenas administradores podem consultar todos os chamados."
            );
        }

        return chamadoRepository.findAllByOrderByCriadoEmDesc()
            .stream()
            .map(this::converterParaDTO)
            .toList();
}
}