package com.eventos.api;

import com.eventos.api.dto.EventoRequest;
import com.eventos.controller.EventoController;
import com.eventos.model.Evento;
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

import java.time.LocalDateTime;
import java.util.List;

/**
 * Endpoints REST de Evento. Esta classe é a única "tradutora" entre
 * HTTP/JSON e o EventoController — nenhuma regra de negócio mora aqui.
 */
@RestController
@RequestMapping("/api/eventos")
public class EventoRestController {

    private final EventoController eventoController;

    public EventoRestController(EventoController eventoController) {
        this.eventoController = eventoController;
    }

    @PostMapping
    public ResponseEntity<Evento> cadastrar(@RequestBody EventoRequest requisicao) {
        Evento evento = eventoController.cadastrar(
                requisicao.getNome(),
                requisicao.getJogo(),
                LocalDateTime.parse(requisicao.getDataHora()),
                requisicao.getLocal(),
                requisicao.getEndereco(),
                requisicao.getCapacidadeTotal(),
                requisicao.getPrecoBase());
        return ResponseEntity.status(HttpStatus.CREATED).body(evento);
    }

    @GetMapping
    public List<Evento> listarTodos() {
        return eventoController.consultarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Evento> buscarPorId(@PathVariable Integer id) {
        return eventoController.consultarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public Evento atualizar(@PathVariable Integer id, @RequestBody EventoRequest requisicao) {
        return eventoController.atualizar(
                id,
                requisicao.getNome(),
                requisicao.getJogo(),
                LocalDateTime.parse(requisicao.getDataHora()),
                requisicao.getLocal(),
                requisicao.getEndereco(),
                requisicao.getCapacidadeTotal(),
                requisicao.getPrecoBase());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        eventoController.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
