package com.alves.capsula;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.alves.capsula.dto.usuario.UsuarioCadastroRequestDTO;
import com.alves.capsula.entity.Usuario;
import com.alves.capsula.service.UsuarioService;

@SpringBootTest 
public class UsuarioServiceTest {
    @Autowired
    private UsuarioService usuarioService;

    @Test 
    void deveSalvarComSeguranca(){
        UsuarioCadastroRequestDTO dados = new UsuarioCadastroRequestDTO();
        dados.setNome("Teste seguranca");
        dados.setEmail("email@teste.com");
        dados.setSenha("Senha@123");
        Usuario salvo = usuarioService.cadastrarUsuario(dados);

        System.out.println(salvo.getNome());
        System.out.println(salvo.getHashSenha());
        System.out.println(salvo.getPerfil());
        System.out.println(salvo.getId());
    }

    @Test 
    void deveBuscarUsuarioPorIa(){
        
    }
}
