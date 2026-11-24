package com.eventos.api;

import com.eventos.api.dto.ClienteRequest;
import com.eventos.controller.ClienteController;
import com.eventos.model.Cliente;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteRestController {

    private final ClienteController clienteController;

    public ClienteRestController(ClienteController clienteController) {
        this.clienteController = clienteController;
    }

    @PostMapping
    public ResponseEntity<Cliente> cadastrar(@RequestBody ClienteRequest requisicao) {
        Cliente cliente = clienteController.cadastrar(
                requisicao.getNome(),
                requisicao.getCpf(),
                requisicao.getEmail(),
                requisicao.getTelefone(),
                LocalDate.parse(requisicao.getDataNascimento()),
                requisicao.getEndereco());
        return ResponseEntity.status(HttpStatus.CREATED).body(cliente);
    }

    @GetMapping
    public List<Cliente> listarTodos() {
        return clienteController.consultarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscarPorId(@PathVariable Integer id) {
        return clienteController.consultarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public Cliente atualizar(@PathVariable Integer id, @RequestBody ClienteRequest requisicao) {
        return clienteController.atualizar(
                id,
                requisicao.getNome(),
                requisicao.getCpf(),
                requisicao.getEmail(),
                requisicao.getTelefone(),
                LocalDate.parse(requisicao.getDataNascimento()),
                requisicao.getEndereco());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        clienteController.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
