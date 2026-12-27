package com.dio.cliente.interfaces.web;

import com.dio.cliente.dominio.StatusCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Form-backing bean (JavaBean mutável) para os formulários Thymeleaf.
 *
 * <p>Diferente dos DTOs (records imutáveis), o binding de formulário do Spring
 * (`@ModelAttribute` + `th:field`) exige setters — por isso este bean é mutável.
 * Os records continuam sendo o contrato da API REST.
 */
public class ClienteForm {

    @NotBlank(message = "nome é obrigatório")
    private String nome;

    @NotBlank(message = "documento é obrigatório")
    private String documento;

    private String telefone;

    @Email(message = "e-mail inválido")
    private String email;

    private String origem;

    private StatusCliente status = StatusCliente.LEAD;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOrigem() {
        return origem;
    }

    public void setOrigem(String origem) {
        this.origem = origem;
    }

    public StatusCliente getStatus() {
        return status;
    }

    public void setStatus(StatusCliente status) {
        this.status = status;
    }
}
