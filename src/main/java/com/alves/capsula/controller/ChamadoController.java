package com.alves.capsula.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alves.capsula.dto.chamado.AlterarPrioridadeDTO;
import com.alves.capsula.dto.chamado.ChamadoRequestDTO;
import com.alves.capsula.dto.chamado.ChamadoResponseDTO;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.exception.RecursoNaoEncontradoException;
import com.alves.capsula.repository.UsuarioRepository;
import com.alves.capsula.service.ChamadoService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/chamados")
public class ChamadoController {
    private final ChamadoService chamadoService;
    private final UsuarioRepository usuarioRepository;

    public ChamadoController(ChamadoService chamadoService, UsuarioRepository usuarioRepository){
        this.chamadoService = chamadoService;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario obterUsuarioAutenticado(Jwt jwt){
        return usuarioRepository.findByEmail(jwt.getSubject()).orElseThrow(() -> new RecursoNaoEncontradoException("Usuario autenticado não encontrado"));
    }

    @PostMapping
    public ResponseEntity<ChamadoResponseDTO> criarChamado(@Valid @RequestBody ChamadoRequestDTO dados, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        ChamadoResponseDTO resposta = chamadoService.criarChamado(dados, usuario);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping("/disponiveis")
    public ResponseEntity<List<ChamadoResponseDTO>> verChamadosDisponiveis(@AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        List<ChamadoResponseDTO> resposta = chamadoService.verChamadosDisponiveis(usuario);

        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/{id}/aceitar")
    public ResponseEntity<ChamadoResponseDTO> aceitarChamado(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        ChamadoResponseDTO resposta = chamadoService.aceitarChamado(id, usuario);

        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/{id}/deslocamento")
    public ResponseEntity<ChamadoResponseDTO> iniciarDeslocamento(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        ChamadoResponseDTO resposta = chamadoService.iniciarDeslocamento(id, usuario);

        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/{id}/atendimento")
    public ResponseEntity<ChamadoResponseDTO> iniciarAtendimento(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        ChamadoResponseDTO resposta = chamadoService.iniciarAtendimento(id, usuario);

        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<ChamadoResponseDTO> finalizarChamado(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        ChamadoResponseDTO resposta = chamadoService.finalizarAtendimento(id, usuario);

        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ChamadoResponseDTO> cancelarChamado(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        ChamadoResponseDTO resposta = chamadoService.cancelarChamado(id, usuario);

        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/{id}/prioridade")
    public ResponseEntity<ChamadoResponseDTO> mudarPrioridade(@PathVariable Long id, @Valid @RequestBody AlterarPrioridadeDTO dados ,@AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        ChamadoResponseDTO resposta = chamadoService.mudarPrioridadeChamado(id, usuario, dados.getPrioridade());

        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/meus")
    public ResponseEntity <List<ChamadoResponseDTO>> meusChamados(@AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);
        List<ChamadoResponseDTO> resposta = chamadoService.meusChamados(usuario);

        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/meus/{id}")
    public ResponseEntity <ChamadoResponseDTO> consultarChamado(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);
        ChamadoResponseDTO resposta = chamadoService.meuChamado(usuario, id);

        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/todos")
    public ResponseEntity<List<ChamadoResponseDTO>> listarTodosChamados(@AuthenticationPrincipal Jwt jwt) {
        Usuario usuario = obterUsuarioAutenticado(jwt);

        List<ChamadoResponseDTO> resposta = chamadoService.listarTodosChamados(usuario);

        return ResponseEntity.ok(resposta);
}
}
