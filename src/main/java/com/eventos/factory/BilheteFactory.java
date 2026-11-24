package com.eventos.factory;

import com.eventos.model.Bilhete;
import com.eventos.model.BilheteCamarote;
import com.eventos.model.BilhetePista;
import com.eventos.model.BilheteVIP;
import com.eventos.model.TipoBilhete;

import java.util.UUID;

/**
 * FACTORY METHOD: centraliza a criação dos subtipos de Bilhete,
 * de modo que Controller/Command nunca façam "new BilhetePista()"
 * diretamente (baixo acoplamento com as classes concretas).
 */
public class BilheteFactory {

    public static Bilhete criarBilhete(TipoBilhete tipo) {
        Bilhete bilhete;
        switch (tipo) {
            case PISTA:
                bilhete = new BilhetePista();
                break;
            case VIP:
                bilhete = new BilheteVIP();
                break;
            case CAMAROTE:
                bilhete = new BilheteCamarote();
                break;
            default:
                throw new IllegalArgumentException("Tipo de bilhete não suportado: " + tipo);
        }
        bilhete.setCodigo(gerarCodigo(tipo));
        return bilhete;
    }

    private static String gerarCodigo(TipoBilhete tipo) {
        return tipo.name().substring(0, 3) + "-" + UUID.randomUUID().toString()
                .substring(0, 8).toUpperCase();
    }
}
