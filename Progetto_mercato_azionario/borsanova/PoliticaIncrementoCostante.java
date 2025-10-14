package borsanova;

import borsanova.Borsa.Azione;

/**
 * Implementazione di una politica di prezzo con incremento costante.
 * Con questa politica, il prezzo di acquisto delle azioni viene aumentato 
 * di un valore fisso, mentre il prezzo di vendita rimane invariato.
 */
class PoliticaIncrementoCostante implements PoliticaPrezzo {

    /**
     * Valore costante di incremento applicato al prezzo di acquisto.
     */
    private final int incremento; 

    /**
     * Costruttore della politica di incremento costante.
     *
     * @param incremento il valore costante da aggiungere al prezzo di acquisto
     * @throws IllegalArgumentException se l'incremento è negativo
     */
    public PoliticaIncrementoCostante(int incremento) {
        if (incremento < 0) 
            throw new IllegalArgumentException("L'incremento deve essere un valore positivo.");
        this.incremento = incremento;
    }

    /**
     * Calcola il nuovo prezzo di acquisto delle azioni, aumentando il prezzo corrente 
     * dell'azione di un valore fisso specificato dall'incremento.
     *
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni coinvolte (non utilizzata in questa implementazione)
     * @return il prezzo di acquisto aggiornato, pari al prezzo corrente dell'azione più l'incremento
     * @throws NullPointerException se {@code azione} è {@code null}
     */
    @Override
    public int aggiornaPrezzoAcquisto(Azione azione, int quantita) {
        int prezzoCorrente = azione.getPrezzoCorrente();
        return prezzoCorrente + incremento;
    }

    /**
     * Restituisce il prezzo di vendita delle azioni. 
     * Per questa politica, il prezzo di vendita rimane invariato rispetto al prezzo corrente dell'azione.
     *
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni coinvolte (non utilizzata in questa implementazione)
     * @return il prezzo corrente dell'azione
     * @throws NullPointerException se {@code azione} è {@code null}
     */
    @Override
    public int aggiornaPrezzoVendita(Azione azione, int quantita) {
        return azione.getPrezzoCorrente();
    }
}
