package com.alves.capsula.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alves.capsula.dto.chat.ChatResponseDTO;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.repository.UsuarioRepository;
import com.alves.capsula.service.ChatService;

@RestController
@RequestMapping("/api/chats")
public class ChatController {
    private final ChatService chatService;
    private final UsuarioRepository usuarioRepository;

    public ChatController(ChatService chatService, UsuarioRepository usuarioRepository){
        this.chatService = chatService;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario obterUsuarioAutenticado(Jwt jwt){
        return usuarioRepository.findByEmail(jwt.getSubject()).orElseThrow(() -> new IllegalStateException("Usuario autenticado não encontrado"));
    }


    @GetMapping("/meus")
    public ResponseEntity <List<ChatResponseDTO>> buscarMeusChats(@AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);
        List<ChatResponseDTO> resposta = chatService.listarMeusChats(usuario);

        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/chamados/{chamadoId}")
    public ResponseEntity <ChatResponseDTO> buscarChatPorChamado(@PathVariable Long chamadoId, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);
        ChatResponseDTO resposta = chatService.buscarChatPorChamado(chamadoId, usuario);

        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/{chatId}")
    public ResponseEntity<ChatResponseDTO> buscarChatPorId(@PathVariable Long chatId, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);
        ChatResponseDTO resposta = chatService.buscarChatPorId(chatId, usuario);

        return ResponseEntity.ok(resposta);
    }

    

}
