package com.alves.capsula.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alves.capsula.dto.Auth.AuthRequestDTO;
import com.alves.capsula.dto.Auth.AuthResponseDTO;
import com.alves.capsula.dto.usuario.UsuarioCadastroRequestDTO;
import com.alves.capsula.dto.usuario.UsuarioResponseDTO;
import com.alves.capsula.service.AuthService;
import com.alves.capsula.service.UsuarioService;

import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UsuarioService usuarioService;
    public AuthController(AuthService authService, UsuarioService usuarioService){
        this.authService = authService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO dados){
        AuthResponseDTO response = authService.authenticar(dados);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponseDTO> cadastrar(@Valid @RequestBody UsuarioCadastroRequestDTO dados) {

    UsuarioResponseDTO response = usuarioService.cadastrarUsuario(dados);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
}
