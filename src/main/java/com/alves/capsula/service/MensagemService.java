package com.alves.capsula.service;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alves.capsula.dto.mensagem.MensagemRequestDTO;
import com.alves.capsula.dto.mensagem.MensagemResponseDTO;
import com.alves.capsula.entity.Chamado;
import com.alves.capsula.entity.Chat;
import com.alves.capsula.entity.Mensagem;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.entity.enums.PerfilEnum;
import com.alves.capsula.entity.enums.StatusChamadoEnum;
import com.alves.capsula.exception.RecursoNaoEncontradoException;
import com.alves.capsula.exception.RegraNegocioException;
import com.alves.capsula.repository.ChatRepository;
import com.alves.capsula.repository.MensagemRepository;
import org.springframework.security.access.AccessDeniedException;

@Service 
public class MensagemService {
    //enviar mensagem, buscar mensagens, validar participantes, validar chat ativo
    private final MensagemRepository mensagemRepository;
    private final ChatRepository chatRepository;

    public MensagemService(MensagemRepository mensagemRepository, ChatRepository chatRepository){
        this.mensagemRepository = mensagemRepository;
        this.chatRepository = chatRepository;
    }

    @Transactional(readOnly = true)
    public void validarAcessoChat(Long chatId, Usuario usuarioLogado) {
        Usuario usuarioAutenticado = validarUsuario(usuarioLogado);
        Chat chat = chatRepository.findById(validarId(chatId, "Chat")).orElseThrow(() -> new RecursoNaoEncontradoException("Chat não encontrado"));
        validarAcessoAoChatPersistido(chat, usuarioAutenticado);
    }
    
    private void validarEstruturaChat(Chat chat) {
        if (chat.getChamado() == null) {
            throw new IllegalStateException("Chat sem chamado válido.");
        }

        if (chat.getChamado().getSolicitante() == null ||
            chat.getTecnicoResponsavel() == null) {
            throw new IllegalStateException("Chat sem participantes válidos.");
        }
    }

    private void validarAcessoAoChatPersistido(Chat chat, Usuario usuarioLogado) {

        if (chat.getChamado() == null) {
            throw new IllegalStateException("Chat sem chamado válido");
        }

        if (chat.getChamado().getSolicitante() == null ||
            chat.getTecnicoResponsavel() == null) {
            throw new IllegalStateException("Chat sem participantes válidos");
        }

        

        Long usuarioId = usuarioLogado.getId();

        Long solicitanteId = chat.getChamado().getSolicitante().getId();
        Long tecnicoId = chat.getTecnicoResponsavel().getId();

        boolean ehSolicitante = usuarioId.equals(solicitanteId);
        boolean ehTecnico = usuarioId.equals(tecnicoId);
        boolean ehAdministrador =
            usuarioLogado.getPerfil() == PerfilEnum.ADMINISTRADOR;

        if (!ehSolicitante && !ehTecnico && !ehAdministrador) {
            throw new AccessDeniedException(
                "Usuário sem permissão para acessar o chat."
            );
        }
    }

    private Long validarId(Long id, String recurso){
        if(id == null || id <= 0 ){
            throw new IllegalArgumentException(recurso + " inválido");
        }
        return id;
    }
    
    private Usuario validarUsuario(Usuario usuarioLogado){
        if(usuarioLogado == null || usuarioLogado.getId() == null || usuarioLogado.getId() <= 0){
            throw new AccessDeniedException("Usuario não logado");
        }
        return usuarioLogado;
    }
    
    private void validarParticipantes(Chat chat, Usuario usuarioLogado) {
        validarEstruturaChat(chat);

        Long usuarioId = usuarioLogado.getId();

        Long solicitanteId = chat.getChamado().getSolicitante().getId();
        Long tecnicoId = chat.getTecnicoResponsavel().getId();

        boolean ehSolicitante = usuarioId.equals(solicitanteId);
        boolean ehTecnicoResponsavel = usuarioId.equals(tecnicoId);

        boolean ehAdministrador =
            usuarioLogado.getPerfil() == PerfilEnum.ADMINISTRADOR;

        boolean podeEnviarMensagem = ehTecnicoResponsavel || (ehSolicitante && !ehAdministrador);

        if (!podeEnviarMensagem) {
            throw new AccessDeniedException("Usuário não autorizado a enviar mensagens nesta conversa.");
        }
    }
    
    private void validarChatAtivo(Chamado chamado){

        StatusChamadoEnum status = chamado.getStatusChamado();

        if(status == StatusChamadoEnum.FINALIZADO || status == StatusChamadoEnum.CANCELADO || status == StatusChamadoEnum.PENDENTE){
            throw new RegraNegocioException("Não é possivel mandar mensagem neste chamado");
        }
    }
    
    private void validarConteudoMensagem(String conteudo){
        if(conteudo == null || conteudo.isBlank()){
            throw new IllegalArgumentException("Mensagem não pode ser em branco");
        }
        if (conteudo.length() > 5000){
            throw new IllegalArgumentException("A mensagem deve ter no maximo 5000 caracteres");
        }
    }

    private MensagemResponseDTO converterParaDTO(Mensagem mensagem) {

        MensagemResponseDTO dto = new MensagemResponseDTO();

        dto.setId(mensagem.getId());
        dto.setChatId(mensagem.getChat().getId());
        dto.setRemetenteId(mensagem.getRemetente().getId());

        dto.setRemetenteNome(mensagem.getRemetente().getNome());

        dto.setDestinatarioId(mensagem.getDestinatario().getId());

        dto.setDestinatarioNome(mensagem.getDestinatario().getNome());

        dto.setConteudo(mensagem.getConteudo());

        dto.setCriadoEm(mensagem.getCriadoEm());

        return dto;
    }

    @Transactional
    public MensagemResponseDTO enviarMensagem(Long chamadoId, Usuario usuarioLogado, MensagemRequestDTO dados) {

        validarUsuario(usuarioLogado);

        if(dados == null){
            throw new IllegalArgumentException("Os dados da mensagem não foram informados");
        }

        Chat chat = chatRepository.findByChamado_Id(validarId(chamadoId, "Chamado")).orElseThrow(() ->new RecursoNaoEncontradoException("Chat não encontrado."));

        Chamado chamado = chat.getChamado();

        validarParticipantes(chat, usuarioLogado);
        validarChatAtivo(chamado);
        validarConteudoMensagem(dados.getConteudo());

        Mensagem mensagem = new Mensagem();

        mensagem.setChat(chat);
        mensagem.setRemetente(usuarioLogado);
        mensagem.setConteudo(dados.getConteudo().trim());
        mensagem.setCriadoEm(LocalDateTime.now());

        if (usuarioLogado.getId().equals(chat.getTecnicoResponsavel().getId())) {
            mensagem.setDestinatario(chat.getChamado().getSolicitante());
            } else {
            mensagem.setDestinatario(chat.getTecnicoResponsavel());
        }

        Mensagem mensagemSalva = mensagemRepository.save(mensagem);

        return converterParaDTO(mensagemSalva);
    }
    
    @Transactional(readOnly = true)
    public List<MensagemResponseDTO> buscarMensagem(Long chamadoId, Usuario usuarioLogado) {
        Usuario usuarioAutenticado = validarUsuario(usuarioLogado);

        Chat chat = chatRepository.findByChamado_Id(validarId(chamadoId, "Chamado")).orElseThrow(() ->new RecursoNaoEncontradoException("Chat não encontrado."));
        validarAcessoAoChatPersistido(chat, usuarioAutenticado);

        return mensagemRepository.findByChat_IdOrderByCriadoEmAsc(chat.getId()).stream().map(this::converterParaDTO).toList();
    }
}
