package com.eventos.command;

import com.eventos.dao.BilheteDAO;
import com.eventos.dao.ComprovanteDAO;
import com.eventos.model.Bilhete;
import com.eventos.model.Comprovante;
import com.eventos.model.StatusBilhete;

/**
 * COMMAND: valida a entrada do participante no evento a partir
 * do código QR do comprovante (relacionamento 1:1 com o bilhete).
 */
public class CheckInCommand implements Command<Comprovante> {

    private final ComprovanteDAO comprovanteDAO;
    private final BilheteDAO bilheteDAO;
    private final String codigoQR;

    public CheckInCommand(ComprovanteDAO comprovanteDAO, BilheteDAO bilheteDAO, String codigoQR) {
        this.comprovanteDAO = comprovanteDAO;
        this.bilheteDAO = bilheteDAO;
        this.codigoQR = codigoQR;
    }

    @Override
    public Comprovante executar() {
        Comprovante comprovante = buscarComprovantePorQR();

        if (comprovante.isValidadoNaEntrada()) {
            throw new IllegalStateException("Este comprovante já foi utilizado.");
        }

        Bilhete bilhete = bilheteDAO.consultarPorId(comprovante.getIdBilhete())
                .orElseThrow(() -> new IllegalStateException("Bilhete vinculado não encontrado."));

        if (bilhete.getStatus() != StatusBilhete.PAGO) {
            throw new IllegalStateException("Bilhete não está apto para check-in: " + bilhete.getStatus());
        }

        comprovante.setValidadoNaEntrada(true);
        comprovanteDAO.atualizar(comprovante);

        bilhete.setStatus(StatusBilhete.UTILIZADO);
        bilheteDAO.atualizar(bilhete);

        return comprovante;
    }

    private Comprovante buscarComprovantePorQR() {
        return comprovanteDAO.consultarPorCodigoQR(codigoQR)
                .orElseThrow(() -> new IllegalArgumentException("Comprovante não encontrado para QR informado."));
    }
}
