package com.alves.capsula.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alves.capsula.dto.mensagem.MensagemRequestDTO;
import com.alves.capsula.dto.mensagem.MensagemResponseDTO;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.exception.RecursoNaoEncontradoException;
import com.alves.capsula.repository.UsuarioRepository;
import com.alves.capsula.service.MensagemService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/mensagens")
public class MensagensController {
    private final MensagemService mensagemService;
    private final UsuarioRepository usuarioRepository;
    
    public MensagensController(MensagemService mensagemService, UsuarioRepository usuarioRepository){
        this.mensagemService = mensagemService;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario obterUsuarioAutenticado(Jwt jwt){
        return usuarioRepository.findByEmail(jwt.getSubject()).orElseThrow(() -> new RecursoNaoEncontradoException("Usuario autenticado não encontrado"));
    }

    @PostMapping("/chamado/{chamadoId}")
    public ResponseEntity<MensagemResponseDTO> enviarMensagem(@PathVariable Long chamadoId, @Valid @RequestBody MensagemRequestDTO dados, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);
        MensagemResponseDTO resposta = mensagemService.enviarMensagem(chamadoId, usuario, dados);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping("/chamado/{chamadoId}")
    public ResponseEntity<List<MensagemResponseDTO>> buscarMensagem(@PathVariable Long chamdLongId, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        List<MensagemResponseDTO> resposta = mensagemService.buscarMensagem(chamdLongId, usuario);
        
        return ResponseEntity.ok(resposta);
    }
}
