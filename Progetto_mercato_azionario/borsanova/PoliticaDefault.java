package borsanova;

import borsanova.Borsa.Azione;

/**
 * Implementazione predefinita di una politica di prezzo. 
 * Questa politica non modifica il prezzo di acquisto o vendita delle azioni,
 * mantenendo invariato il prezzo corrente dell'azione.
 */
public class PoliticaDefault implements PoliticaPrezzo {
    /**
     * Costruttore predefinito per classe PoliticasDefault
     */
    public PoliticaDefault(){

    }
    @Override
    public int aggiornaPrezzoAcquisto(Azione azione, int quantita) {
        return azione.getPrezzoCorrente();
    }

    @Override
    public int aggiornaPrezzoVendita(Azione azione, int quantita) {
        return azione.getPrezzoCorrente();
    }
}

