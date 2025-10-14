package borsanova;

import borsanova.Borsa.Azione;

/**
 * Implementazione di una politica di variazione costante del prezzo delle azioni.
 * La variazione è un valore fisso che viene applicato al prezzo corrente:
 * - In caso di acquisto, il prezzo aumenta della costante.
 * - In caso di vendita, il prezzo diminuisce della costante, ma non può scendere sotto 1.
 */
public class PoliticaVariazioneCostante implements PoliticaPrezzo {

    /**
     * Il valore costante di variazione del prezzo. 
     * Deve essere positivo.
     */
    private final int costante;

    /**
     * Costruttore per creare una politica di variazione costante.
     *
     * @param costante il valore di variazione costante del prezzo
     * @throws IllegalArgumentException se la costante è negativa
     */
    public PoliticaVariazioneCostante(int costante) {
        if (costante < 0) {
            throw new IllegalArgumentException("La costante deve essere positiva.");
        }
        this.costante = costante;
    }

    /**
     * Aggiorna il prezzo di acquisto di un'azione aggiungendo la costante al prezzo corrente.
     *
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni acquistate (maggiore o uguale a zero)
     * @return il nuovo prezzo di acquisto calcolato aggiungendo la costante
     * @throws NullPointerException se {@code azione} è {@code null}
     * @throws IllegalArgumentException se {@code quantita} è negativa
     */
    @Override
    public int aggiornaPrezzoAcquisto(Azione azione, int quantita) {
        return azione.getPrezzoCorrente() + costante;
    }

    /**
     * Aggiorna il prezzo di vendita di un'azione sottraendo la costante dal prezzo corrente.
     * Il prezzo di vendita non scenderà mai sotto 1.
     *
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni vendute (maggiore o uguale a zero)
     * @return il nuovo prezzo di vendita calcolato sottraendo la costante,
     *         ma non inferiore a 1
     * @throws NullPointerException se {@code azione} è {@code null}
     * @throws IllegalArgumentException se {@code quantita} è negativa
     */
    @Override
    public int aggiornaPrezzoVendita(Azione azione, int quantita) {
        int prezzoCorrente = azione.getPrezzoCorrente();
        if (prezzoCorrente > costante) {
            return prezzoCorrente - costante;
        } else {
            return 1; // Assicura che il prezzo non scenda sotto 1
        }
    }
}
