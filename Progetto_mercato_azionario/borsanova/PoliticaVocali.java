package borsanova;

import java.util.Set;

import borsanova.Borsa.Azione;

/**
 * Implementazione di una politica di prezzo basata su vocali e lettere specifiche.
 * Le azioni "coinvolte" sono quelle la cui azienda o borsa:
 * - Hanno un nome che inizia per una vocale (a, e, i, o, u, maiuscole o minuscole).
 * - Oppure il cui nome coincide, a meno di maiuscole o minuscole, con una lettera specificata.
 * 
 * Per queste azioni:
 * - Il prezzo di acquisto raddoppia.
 * - Il prezzo di vendita viene dimezzato, ma non può scendere sotto 1.
 */
public class PoliticaVocali implements PoliticaPrezzo {

    /**
     * Insieme di lettere specifiche che identificano le azioni coinvolte.
     * Include la lettera specificata in maiuscolo e minuscolo.
     */
    private final Set<Character> lettera;

    /**
     * Costruttore per creare una politica basata su una lettera specifica e vocali.
     *
     * @param lettera la lettera specifica che identifica le azioni coinvolte
     * @throws IllegalArgumentException se il carattere fornito non è una lettera
     */
    public PoliticaVocali(char lettera) {
        if (!Character.isLetter(lettera)) {
            throw new IllegalArgumentException("Il carattere deve essere una lettera.");
        }
        this.lettera = Set.of(Character.toLowerCase(lettera), Character.toUpperCase(lettera));
    }

    /**
     * Determina se l'azione è "coinvolta" nella politica.
     * Un'azione è considerata coinvolta se il nome della sua azienda o borsa:
     * - Inizia per una vocale (a, e, i, o, u, maiuscole o minuscole), oppure
     * - Inizia per la lettera specificata (maiuscola o minuscola).
     *
     * @param letteraAzienda il primo carattere del nome dell'azienda
     * @param letteraBorsa il primo carattere del nome della borsa
     * @return {@code true} se l'azione è coinvolta, {@code false} altrimenti
     */
    public boolean letteraValida(char letteraAzienda, char letteraBorsa) {
        Set<Character> vocali = Set.of('a', 'e', 'i', 'o', 'u', 'A', 'E', 'I', 'O', 'U');
        return lettera.contains(letteraAzienda) || lettera.contains(letteraBorsa) 
                || vocali.contains(letteraAzienda) || vocali.contains(letteraBorsa);
    }

    /**
     * Aggiorna il prezzo di acquisto di un'azione.
     * Se l'azione è "coinvolta", il prezzo di acquisto raddoppia.
     * Altrimenti, rimane invariato.
     *
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni acquistate (maggiore o uguale a zero)
     * @return il nuovo prezzo di acquisto
     * @throws NullPointerException se {@code azione} è {@code null}
     * @throws IllegalArgumentException se {@code quantita} è negativa
     */
    @Override
    public int aggiornaPrezzoAcquisto(Azione azione, int quantita) {
        char letteraBorsa = azione.getNomeBorsa().charAt(0);
        char letteraAzienda = azione.getNomeAzienda().charAt(0);
        int prezzoCorrente = azione.getPrezzoCorrente();
        if (letteraValida(letteraAzienda, letteraBorsa)) {
            return prezzoCorrente * 2;
        }
        return prezzoCorrente;
    }

    /**
     * Aggiorna il prezzo di vendita di un'azione.
     * Se l'azione è "coinvolta", il prezzo di vendita viene dimezzato.
     * Tuttavia, il prezzo non può scendere sotto 1.
     * Se l'azione non è "coinvolta", il prezzo rimane invariato.
     *
     * @param azione l'azione di riferimento (non {@code null})
     * @param quantita la quantità di azioni vendute (maggiore o uguale a zero)
     * @return il nuovo prezzo di vendita
     * @throws NullPointerException se {@code azione} è {@code null}
     * @throws IllegalArgumentException se {@code quantita} è negativa
     */
    @Override
    public int aggiornaPrezzoVendita(Azione azione, int quantita) {
        char letteraBorsa = azione.getNomeBorsa().charAt(0);
        char letteraAzienda = azione.getNomeAzienda().charAt(0);
        int prezzoCorrente = azione.getPrezzoCorrente();
        if (letteraValida(letteraAzienda, letteraBorsa)) {
            if (prezzoCorrente / 2 <= 1) {
                return 1;
            }
            return prezzoCorrente / 2;
        }
        return prezzoCorrente;
    }
}
