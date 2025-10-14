package borsanova;

import borsanova.Borsa.Azione;

/**
 * Interfaccia che definisce le politiche di aggiornamento del prezzo di acquisto 
 * e di vendita per le azioni in una borsa. 
 * Le implementazioni di questa interfaccia possono applicare logiche diverse 
 * per modificare i prezzi delle azioni in base a specifiche regole di mercato.
 */
public interface PoliticaPrezzo {

    /**
     * Aggiorna il prezzo di acquisto di un'azione in base alla politica specifica.
     * Questo metodo può, ad esempio, incrementare il prezzo corrente in base alla quantità 
     * di azioni acquistate o a una regola predefinita.
     * 
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni acquistate (maggiore o uguale a zero)
     * @return il nuovo prezzo di acquisto calcolato in base alla politica
     * @throws NullPointerException se {@code azione} è {@code null}
     * @throws IllegalArgumentException se {@code quantita} è negativa
     */
    int aggiornaPrezzoAcquisto(Azione azione, int quantita);

    /**
     * Aggiorna il prezzo di vendita di un'azione in base alla politica specifica.
     * Questo metodo può, ad esempio, diminuire il prezzo corrente in base alla quantità 
     * di azioni vendute o a una regola predefinita.
     * 
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni vendute (maggiore o uguale a zero)
     * @return il nuovo prezzo di vendita calcolato in base alla politica
     * @throws NullPointerException se {@code azione} è {@code null}
     * @throws IllegalArgumentException se {@code quantita} è negativa
     */
    int aggiornaPrezzoVendita(Azione azione, int quantita);
}
