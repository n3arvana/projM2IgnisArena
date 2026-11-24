package com.eventos.api;

import com.eventos.api.dto.CheckInRequest;
import com.eventos.api.dto.EmitirBilheteRequest;
import com.eventos.command.EmitirBilheteResultado;
import com.eventos.controller.BilheteController;
import com.eventos.model.Bilhete;
import com.eventos.model.Comprovante;
import com.eventos.model.TipoAdicional;
import com.eventos.model.TipoBilhete;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bilhetes")
public class BilheteRestController {

    private final BilheteController bilheteController;

    public BilheteRestController(BilheteController bilheteController) {
        this.bilheteController = bilheteController;
    }

    /** Endpoint da automação de negócio: emite bilhete com preço dinâmico por lote. */
    @PostMapping("/emitir")
    public ResponseEntity<EmitirBilheteResultado> emitir(@RequestBody EmitirBilheteRequest requisicao) {
        EmitirBilheteResultado resultado = bilheteController.emitir(
                requisicao.getIdEvento(),
                requisicao.getIdCliente(),
                converter(TipoBilhete.class, requisicao.getTipo(), "Tipo de bilhete"),
                converterAdicionais(requisicao.getAdicionais()));
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    private List<TipoAdicional> converterAdicionais(List<String> nomes) {
        if (nomes == null) {
            return List.of();
        }
        return nomes.stream()
                .map(nome -> converter(TipoAdicional.class, nome, "Adicional"))
                .toList();
    }

    private <E extends Enum<E>> E converter(Class<E> tipoEnum, String valor, String rotulo) {
        if (valor == null) {
            throw new RequisicaoInvalidaException(rotulo + " não informado.");
        }
        try {
            return Enum.valueOf(tipoEnum, valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RequisicaoInvalidaException(rotulo + " inválido: " + valor);
        }
    }

    @PostMapping("/{id}/cancelar")
    public Bilhete cancelar(@PathVariable Integer id) {
        return bilheteController.cancelar(id);
    }

    @PostMapping("/checkin")
    public Comprovante checkIn(@RequestBody CheckInRequest requisicao) {
        return bilheteController.realizarCheckIn(requisicao.getCodigoQR());
    }

    /** Acesso ao QR do bilhete, para exibir/validar sem precisar digitar o código. */
    @GetMapping("/{id}/comprovante")
    public ResponseEntity<Comprovante> buscarComprovante(@PathVariable Integer id) {
        return bilheteController.consultarComprovante(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<Bilhete> listarTodos() {
        return bilheteController.consultarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bilhete> buscarPorId(@PathVariable Integer id) {
        return bilheteController.consultarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/evento/{idEvento}")
    public List<Bilhete> listarPorEvento(@PathVariable Integer idEvento) {
        return bilheteController.consultarPorEvento(idEvento);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        bilheteController.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
