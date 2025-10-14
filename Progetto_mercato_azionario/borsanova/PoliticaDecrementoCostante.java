package borsanova;

import borsanova.Borsa.Azione;

/**
 * Implementazione di una politica di prezzo con decremento costante.
 * Questa politica prevede che il prezzo dell'azion si riduca di un valore fisso ad ogni vendita,
 * mentre il prezzo rimane invariato ad ogni acquisto.
 */
class PoliticaDecrementoCostante implements PoliticaPrezzo {

    /**
     * Valore costante di decremento da applicare al prezzo di vendita delle azioni.
     */
    private final int decremento;

    /**
     * Costruttore della politica di decremento costante.
     *
     * @param decremento il valore costante da sottrarre al prezzo di vendita
     * @throws IllegalArgumentException se il valore di decremento è negativo
     */
    public PoliticaDecrementoCostante(int decremento) {
        if (decremento < 0) {
            throw new IllegalArgumentException("Il decremento deve essere positivo.");
        }
        this.decremento = decremento;
    }

    /**
     * Restituisce il prezzo di acquisto delle azioni.
     * Per questa politica, il prezzo di acquisto non viene modificato e rimane 
     * pari al prezzo corrente dell'azione.
     *
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni coinvolte (non utilizzata in questa implementazione)
     * @return il prezzo corrente dell'azione
     */
    @Override
    public int aggiornaPrezzoAcquisto(Azione azione, int quantita) {
        // Nessuna modifica al prezzo di acquisto nella politica di decremento costante
        return azione.getPrezzoCorrente();
    }

    /**
     * Restituisce il prezzo di vendita delle azioni, riducendolo di un valore costante 
     * specificato dal decremento. Se il prezzo corrente è inferiore o uguale al valore 
     * di decremento, il prezzo di vendita viene fissato a 1.
     *
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni coinvolte (non utilizzata in questa implementazione)
     * @return il prezzo di vendita aggiornato, o 1 se il decremento renderebbe il prezzo negativo o zero
     */
    @Override
    public int aggiornaPrezzoVendita(Azione azione, int quantita) {
        int prezzoCorrente = azione.getPrezzoCorrente();
        if (prezzoCorrente > decremento) {
            return prezzoCorrente - decremento;
        } else {
            return 1; // Il prezzo minimo di vendita è fissato a 1
        }
    }
}
