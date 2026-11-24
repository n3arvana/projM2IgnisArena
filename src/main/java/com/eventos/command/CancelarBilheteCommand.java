package com.eventos.command;

import com.eventos.dao.BilheteDAO;
import com.eventos.dao.EventoDAO;
import com.eventos.model.Bilhete;
import com.eventos.model.Evento;
import com.eventos.model.StatusBilhete;

/**
 * COMMAND: cancela um bilhete e devolve a vaga à capacidade
 * disponível do evento (mantém a integridade do relacionamento 1:n).
 */
public class CancelarBilheteCommand implements Command<Bilhete> {

    private final BilheteDAO bilheteDAO;
    private final EventoDAO eventoDAO;
    private final Integer idBilhete;

    public CancelarBilheteCommand(BilheteDAO bilheteDAO, EventoDAO eventoDAO, Integer idBilhete) {
        this.bilheteDAO = bilheteDAO;
        this.eventoDAO = eventoDAO;
        this.idBilhete = idBilhete;
    }

    @Override
    public Bilhete executar() {
        Bilhete bilhete = bilheteDAO.consultarPorId(idBilhete)
                .orElseThrow(() -> new IllegalArgumentException("Bilhete não encontrado: " + idBilhete));

        if (bilhete.getStatus() == StatusBilhete.CANCELADO) {
            throw new IllegalStateException("Bilhete já está cancelado.");
        }

        bilhete.setStatus(StatusBilhete.CANCELADO);
        bilheteDAO.atualizar(bilhete);

        devolverVagaAoEvento(bilhete.getIdEvento());
        return bilhete;
    }

    private void devolverVagaAoEvento(Integer idEvento) {
        Evento evento = eventoDAO.consultarPorId(idEvento)
                .orElseThrow(() -> new IllegalStateException("Evento vinculado não encontrado: " + idEvento));
        int novaCapacidade = Math.min(evento.getCapacidadeTotal(), evento.getCapacidadeDisponivel() + 1);
        eventoDAO.atualizarCapacidadeDisponivel(idEvento, novaCapacidade);
    }
}
