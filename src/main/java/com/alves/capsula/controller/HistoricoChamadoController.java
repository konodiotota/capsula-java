package com.alves.capsula.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alves.capsula.entity.Usuario;
import com.alves.capsula.entity.enums.StatusChamadoEnum;
import com.alves.capsula.exception.RecursoNaoEncontradoException;
import com.alves.capsula.repository.UsuarioRepository;
import com.alves.capsula.service.HistoricoChamadoService;
import com.alves.capsula.dto.chamado.HistoricoChamadoResponseDTO;

@RestController
@RequestMapping("/api/historico")
public class HistoricoChamadoController {
    private final HistoricoChamadoService historicoChamadoService;
    private final UsuarioRepository usuarioRepository;

    public HistoricoChamadoController(HistoricoChamadoService historicoChamadoService, UsuarioRepository usuarioRepository){
        this.historicoChamadoService = historicoChamadoService;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario obterUsuarioAutenticado(Jwt jwt){
        return usuarioRepository.findByEmail(jwt.getSubject()).orElseThrow(() -> new RecursoNaoEncontradoException("Usuario não encontrado"));
    }

    @GetMapping("/chamado/{chamadoId}")
    public ResponseEntity<List<HistoricoChamadoResponseDTO>> buscarChamado(@PathVariable Long chamadoId, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        List<HistoricoChamadoResponseDTO> historico = historicoChamadoService.buscarPorChamadoId(chamadoId, usuario);

        return ResponseEntity.ok(historico);
    }

    @GetMapping("/meus")
    public ResponseEntity<List<HistoricoChamadoResponseDTO>> listarMeusChamados(@AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        return ResponseEntity.ok(historicoChamadoService.listarMeusChamados(usuario));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<HistoricoChamadoResponseDTO>> listarPorStatus(@PathVariable StatusChamadoEnum status, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);
        
        return ResponseEntity.ok(historicoChamadoService.listarChamadosStatus(status, usuario));
    }

    @GetMapping("/solicitante/{usuarioId}")
    public ResponseEntity<List<HistoricoChamadoResponseDTO>> listarPorSolicitante(@PathVariable Long usuarioId, @AuthenticationPrincipal Jwt jwt){
        Usuario usuario = obterUsuarioAutenticado(jwt);

        return ResponseEntity.ok(historicoChamadoService.listarChamadosPorIdEUsuario(usuario, usuarioId));
    }
}
