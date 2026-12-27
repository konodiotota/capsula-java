package com.alves.capsula.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.alves.capsula.dto.Auth.AuthRequestDTO;
import com.alves.capsula.dto.Auth.AuthResponseDTO;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.exception.RecursoNaoEncontradoException;
import com.alves.capsula.repository.UsuarioRepository;
import com.alves.capsula.dto.usuario.UsuarioResponseDTO;

import org.springframework.security.core.userdetails.UserDetails;


@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService, UsuarioRepository usuarioRepository){
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }
    
    private UsuarioResponseDTO converterParaDTO(Usuario usuario) {

    UsuarioResponseDTO dto = new UsuarioResponseDTO();
    dto.setId(usuario.getId());
    dto.setNome(usuario.getNome());
    dto.setEmail(usuario.getEmail());
    dto.setPerfil(usuario.getPerfil());

    return dto;
}

    public AuthResponseDTO authenticar(AuthRequestDTO dados){
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(dados.getEmail(), dados.getSenha()));

        UserDetails userDetails = (UserDetails)authentication.getPrincipal();
        Usuario usuario = usuarioRepository.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado"));

        String token = jwtService.gerarToken(userDetails);
        AuthResponseDTO response = new AuthResponseDTO();
        response.setAccessToken(token);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtService.getExpirationInSeconds());
        response.setUsuario(converterParaDTO(usuario));
        
        return response;
    }
}
