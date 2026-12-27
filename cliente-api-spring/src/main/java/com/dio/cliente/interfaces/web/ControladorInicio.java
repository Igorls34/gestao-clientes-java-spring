package com.dio.cliente.interfaces.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Redireciona a raiz para a interface web.
 */
@Controller
public class ControladorInicio {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/web/clientes";
    }
}
