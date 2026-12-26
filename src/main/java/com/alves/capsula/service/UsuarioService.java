package com.alves.capsula.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.alves.capsula.dto.usuario.UsuarioCadastroRequestDTO;
import com.alves.capsula.dto.usuario.UsuarioResponseDTO;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.entity.enums.PerfilEnum;
import com.alves.capsula.repository.UsuarioRepository;

@Service 
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
        PasswordEncoder passwordEncoder
    ){this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private UsuarioResponseDTO converterParaDTO(Usuario usuario) {

        UsuarioResponseDTO dto = new UsuarioResponseDTO();

        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setEmail(usuario.getEmail());
        dto.setPerfil(usuario.getPerfil());

        return dto;
    }

    public Optional<UsuarioResponseDTO> buscarUsuarioPorId(Long id, Usuario usuarioLogado){
        if(usuarioLogado.getPerfil() != PerfilEnum.ADMINISTRADOR){
            throw new IllegalAccessError("Usuario sem permissao");
        }
        return usuarioRepository.findById(id).map(this::converterParaDTO);
    }

    public boolean emailJaCadastrado(String email){
        return usuarioRepository.findByEmail(email).isPresent();
    }
    
    public UsuarioResponseDTO cadastrarUsuario(UsuarioCadastroRequestDTO dados){
        if (emailJaCadastrado(dados.getEmail())){
            throw new IllegalArgumentException("Esse email ja esta cadastrado!");
        }

        String senhaUsuario= dados.getSenha();
        if(senhaUsuario == null){
            throw new IllegalArgumentException("Sem senha do usuario");
        }
        int tamanhoSenha= senhaUsuario.length();

        if(tamanhoSenha < 8 || tamanhoSenha > 50){
            throw new IllegalArgumentException("Sua senha deve conter no minimo 8 caracteres e maximo de 50");
        }
        if (!senhaUsuario.matches(".*[^a-zA-Z0-9].*") || senhaUsuario.contains(" ")) {
        throw new IllegalArgumentException("Use caracteres especiais e não use espaços.");
        }
        if (!senhaUsuario.matches(".*[A-Z].*")) {
            throw new IllegalArgumentException("A senha deve conter pelo menos uma letra maiúscula.");
        }

        if (!senhaUsuario.matches(".*[a-z].*")) {
            throw new IllegalArgumentException("A senha deve conter pelo menos uma letra minúscula.");
        }

        if (!senhaUsuario.matches(".*\\d.*")) {
            throw new IllegalArgumentException("A senha deve conter pelo menos um número.");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(dados.getNome());
        usuario.setEmail(dados.getEmail());
        usuario.setHashSenha(passwordEncoder.encode(dados.getSenha()));
        usuario.setPerfil(PerfilEnum.CLIENTE);
        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return converterParaDTO(usuarioSalvo);
    }
}
