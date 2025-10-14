package borsanova;

import borsanova.Borsa.Azione;

/**
 * Implementazione di una politica di prezzo basata su una soglia. 
 * Se l'acquisto o la vendita di un'azione coinvolge una quantità superiore alla soglia specificata:
 * - Nel caso di acquisto, il prezzo dell'azione raddoppia.
 * - Nel caso di vendita, il prezzo dell'azione viene dimezzato, ma non può mai scendere sotto 1.
 */
public class PoliticaSoglia implements PoliticaPrezzo {

    /**
     * Soglia che determina il comportamento della politica. 
     * Se la quantità di azioni coinvolte supera questa soglia, il prezzo viene modificato.
     */
    private final int soglia;

    /**
     * Costruttore per creare una politica basata su soglia.
     *
     * @param soglia il numero di azioni oltre il quale la politica modifica il prezzo
     * @throws IllegalArgumentException se la soglia è negativa
     */
    public PoliticaSoglia(int soglia) {
        if (soglia < 0) {
            throw new IllegalArgumentException("La soglia deve essere un valore positivo.");
        }
        this.soglia = soglia;
    }

    /**
     * Aggiorna il prezzo di acquisto di un'azione in base alla quantità acquistata.
     * Se la quantità acquistata supera la soglia, il prezzo dell'azione raddoppia.
     *
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni acquistate (maggiore o uguale a zero)
     * @return il nuovo prezzo di acquisto, eventualmente modificato
     * @throws NullPointerException se {@code azione} è {@code null}
     * @throws IllegalArgumentException se {@code quantita} è negativa
     */
    @Override
    public int aggiornaPrezzoAcquisto(Azione azione, int quantita) {
        int prezzoCorrente = azione.getPrezzoCorrente();
        if (quantita > soglia) {
            return prezzoCorrente * 2;
        }
        return prezzoCorrente;
    }

    /**
     * Aggiorna il prezzo di vendita di un'azione in base alla quantità venduta.
     * Se la quantità venduta supera la soglia, il prezzo dell'azione viene dimezzato,
     * ma non scenderà mai sotto 1.
     *
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni vendute (maggiore o uguale a zero)
     * @return il nuovo prezzo di vendita, eventualmente modificato
     * @throws NullPointerException se {@code azione} è {@code null}
     * @throws IllegalArgumentException se {@code quantita} è negativa
     */
    @Override
    public int aggiornaPrezzoVendita(Azione azione, int quantita) {
        int prezzoCorrente = azione.getPrezzoCorrente();
        if (quantita > soglia) {
            return Math.max(prezzoCorrente / 2, 1); // Assicura che il prezzo non scenda sotto 1
        }
        return prezzoCorrente;
    }
}
