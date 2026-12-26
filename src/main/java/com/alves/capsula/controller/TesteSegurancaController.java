
package com.alves.capsula.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/teste")
public class TesteSegurancaController {

    @GetMapping
    public String testarAcessoAdministrador() {
        return "Acesso administrativo autorizado!";
    }
}
