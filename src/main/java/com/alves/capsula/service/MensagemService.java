package com.alves.capsula.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.alves.capsula.dto.chat.ChatResponseDTO;
import com.alves.capsula.dto.mensagem.MensagemRequestDTO;
import com.alves.capsula.dto.mensagem.MensagemResponseDTO;
import com.alves.capsula.entity.Chamado;
import com.alves.capsula.entity.Chat;
import com.alves.capsula.entity.Mensagem;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.entity.enums.PerfilEnum;
import com.alves.capsula.entity.enums.StatusChamadoEnum;
import com.alves.capsula.repository.ChamadoRepository;
import com.alves.capsula.repository.ChatRepository;
import com.alves.capsula.repository.MensagemRepository;

@Service 
public class MensagemService {
    //enviar mensagem, buscar mensagens, validar participantes, validar chat ativo
    private final MensagemRepository mensagemRepository;
    private final ChamadoRepository chamadoRepository;
    private final ChatRepository chatRepository;

    public MensagemService(MensagemRepository mensagemRepository, ChamadoRepository chamadoRepository, ChatRepository chatRepository){
        this.mensagemRepository = mensagemRepository;
        this.chamadoRepository = chamadoRepository;
        this.chatRepository = chatRepository;
    }

    public void validarAcessoChat(Long chatId, Usuario usuarioLogado) {
        Usuario usuarioAutenticado = validarUsuario(usuarioLogado);
        Chat chat = chatRepository.findById(validarId(chatId, "Chat")).orElseThrow(() -> new IllegalArgumentException("Chat não encontrado"));
        validarAcessoAoChatPersistido(chat, usuarioAutenticado);
    }
    private void validarAcessoAoChatPersistido(Chat chat, Usuario usuarioAutenticado) {
        if (chat.getChamado() == null){
            throw new IllegalStateException("Chat sem chamado válido");
        }
        if(chat.getChamado().getSolicitante() == null || chat.getTecnicoResponsavel() == null ){
            throw new IllegalStateException("Chat sem participantes válidos");
        }
        Long usuarioId = usuarioAutenticado.getId();
        Long solicitanteId = chat.getChamado().getSolicitante().getId();
        Long tecnicoId = chat.getTecnicoResponsavel().getId();
        boolean ehSolicitante = usuarioId.equals(solicitanteId);
        boolean ehTecnico = usuarioId.equals(tecnicoId);
        boolean ehAdministrador = usuarioAutenticado.getPerfil() == PerfilEnum.ADMINISTRADOR;
        
        if(!ehSolicitante && !ehTecnico && !ehAdministrador){
            throw new SecurityException("Usuario sem permissao para acessar o chat");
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
            throw new IllegalAccessError("Usuario não logado");
        }
        return usuarioLogado;
    }
    private void validarParticipantes(Chat chat, Usuario usuarioLogado){
        Long usuarioId = usuarioLogado.getId();
        Long solicitanteId= chat.getChamado().getSolicitante().getId();
        Long tecnicoId = chat.getTecnicoResponsavel().getId();
        boolean ehSolicitante = usuarioId.equals(solicitanteId);
        boolean ehTecnico = usuarioId.equals(tecnicoId);

        if(!ehSolicitante && !ehTecnico){
            throw new IllegalArgumentException("Usuario não autorizado a participar da conversa");
        }
        if(usuarioLogado.getPerfil() == PerfilEnum.ADMINISTRADOR){
            return;
        }
    }
    private void validarChatAtivo(Chamado chamado){

        StatusChamadoEnum status = chamado.getStatusChamado();

        if(status == StatusChamadoEnum.FINALIZADO || status == StatusChamadoEnum.CANCELADO || status == StatusChamadoEnum.PENDENTE){
            throw new IllegalArgumentException("Não é possivel mandar mensagem neste chamado");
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


    public MensagemResponseDTO enviarMensagem(Long chamadoId, Usuario usuarioLogado, MensagemRequestDTO dados){

        validarUsuario(usuarioLogado);

        Chat chat =  chatRepository.findByChamado_Id(validarId(chamadoId, "Chamado")).orElseThrow(() -> new IllegalArgumentException("chat nao encontrado"));
        
        Chamado chamado = chamadoRepository.findById(chamadoId).orElseThrow(() -> new IllegalArgumentException("Chamado não encontrado"));
        
        validarParticipantes(chat, usuarioLogado);
        validarChatAtivo(chamado);
        validarConteudoMensagem(dados.getConteudo());
        Mensagem mensagem = new Mensagem();

        mensagem.setChat(chat);
        mensagem.setRemetente(usuarioLogado);
        mensagem.setConteudo(dados.getConteudo().trim());
        mensagem.setCriadoEm(LocalDateTime.now());

        if(usuarioLogado.getId().equals(chat.getTecnicoResponsavel().getId())){
            mensagem.setDestinatario(chat.getChamado().getSolicitante());
        }else{
            mensagem.setDestinatario(chat.getTecnicoResponsavel());
        }
        return converterParaDTO(mensagem);
    }

    public List<MensagemResponseDTO> buscarMensagem(Long chamadoId, Usuario usuarioLogado){
        validarUsuario(usuarioLogado);

        Chat chat = chatRepository.findByChamado_Id(chamadoId).orElseThrow(() -> new IllegalArgumentException("Chat não encontrado"));
        validarAcessoChat(chat.getId(), usuarioLogado);

        return mensagemRepository.findByChat_IdOrderByCriadoEmAsc(chat.getId()).stream().map(this::converterParaDTO).toList();
    }
}
