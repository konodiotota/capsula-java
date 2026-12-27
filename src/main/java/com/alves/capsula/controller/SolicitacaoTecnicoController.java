package com.alves.capsula.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alves.capsula.dto.chamado.SolicitacaoTecnicoResponseDTO;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.exception.RecursoNaoEncontradoException;
import com.alves.capsula.repository.UsuarioRepository;
import com.alves.capsula.service.SolicitacaoTecnicoService;

@RestController
@RequestMapping("/api/solicitacao-tecnico")
public class SolicitacaoTecnicoController {
    
    private final SolicitacaoTecnicoService solicitacaoTecnicoService;
    private final UsuarioRepository usuarioRepository;

    public SolicitacaoTecnicoController(SolicitacaoTecnicoService solicitacaoTecnicoService, UsuarioRepository usuarioRepository){
        this.solicitacaoTecnicoService = solicitacaoTecnicoService;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario obterUsuarioAutenticado(Jwt jwt){
        return usuarioRepository.findByEmail(jwt.getSubject()).orElseThrow(() -> new RecursoNaoEncontradoException("Usuario não encontrado"));
    }

    @PostMapping
    public ResponseEntity<SolicitacaoTecnicoResponseDTO> solicitarAcessoTecnico(@AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        SolicitacaoTecnicoResponseDTO resposta = solicitacaoTecnicoService.solicitarAcessoTecnico(usuario);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping("/pendentes")
    public ResponseEntity<List<SolicitacaoTecnicoResponseDTO>> listarPendentes(@AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        return ResponseEntity.ok(solicitacaoTecnicoService.listarSolicitacoesPendentes(usuario));
    }

    @GetMapping
    public ResponseEntity<List<SolicitacaoTecnicoResponseDTO>> listarTodas(@AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        return ResponseEntity.ok(solicitacaoTecnicoService.listarTodasSolicitacoes(usuario));
    }

    @PutMapping("/{solicitacaoId}/aprovar")
    public ResponseEntity<SolicitacaoTecnicoResponseDTO> aprovarSolicitacao(@PathVariable("solicitacaoId") Long solicitacaoId, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario= obterUsuarioAutenticado(jwt);

        return ResponseEntity.ok(solicitacaoTecnicoService.aprovarSolicitacao(solicitacaoId, usuario));
    }
}
