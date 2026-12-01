package com.alves.capsula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.alves.capsula.entity.Usuario;
import com.alves.capsula.entity.enums.PerfilEnum;
import com.alves.capsula.repository.UsuarioRepository;

@SpringBootTest 
public class UsuarioRepositoryTest {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test 
    void deveSalvarEConsultarUsuario(){
        Usuario usuario = new Usuario();
        usuario.setNome("teste usuario lindo eu");
        usuario.setEmail("teste@teste.teste");
        usuario.setHashSenha("senhafoda123");
        usuario.setPerfil(PerfilEnum.CLIENTE);

        Usuario salvo = usuarioRepository.saveAndFlush(usuario);
        Usuario encontrado = usuarioRepository.findById(salvo.getId()).orElseThrow();

        assertNotNull(encontrado.getId());  //verifica se o que encontrou nao seria null
        assertEquals("teste usuario lindo eu", encontrado.getNome());   //verificar se os dois sao iguais
        assertEquals("teste@teste.teste", encontrado.getEmail());
        assertEquals(PerfilEnum.CLIENTE, encontrado.getPerfil());

        System.out.println("Usuario salvo com sucesso");
        System.out.println("ID: " + encontrado.getId());
        System.out.println("Nome: " + encontrado.getNome());
    }
}

