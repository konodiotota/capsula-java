package com.alves.capsula.service;

import org.springframework.stereotype.Service;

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
    }
    private Long validarId(Long id, String recurso){
        if(id <= 0 || id == null){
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

    public Mensagem enviarMensagem(Long chamadoId, String conteudo, Usuario usuarioLogado){

        validarUsuario(usuarioLogado);

        Chat chat =  chatRepository.findByChamado_Id(validarId(chamadoId, "Chamado")).orElseThrow(() -> new IllegalArgumentException("chat nao encontrado"));
        
        Chamado chamado = chamadoRepository.findById(chamadoId).orElseThrow(() -> new IllegalArgumentException("Chamado não encontrado"));
        
        validarParticipantes(chat, usuarioLogado);
        validarChatAtivo(chamado);
        
    }
}
