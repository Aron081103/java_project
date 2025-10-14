package borsanova;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import borsanova.Borsa.Azione;
/**
 * Classe che rappresenta un operatore che può acquistare e vendere azioni in una borsa.
 * Ogni operatore ha un nome univoco, un budget e un portafoglio di azioni possedute.
 * 
 */
public class Operatore implements Comparable<Operatore> {
    /*
     * AF:
     * - `USED_NAMES`: Rappresenta un insieme globale di nomi univoci utilizzati dagli operatori.
     * - `name`: Il nome univoco dell'operatore, usato per identificarlo.
     * - `budget`: Il capitale disponibile per l'acquisto di azioni. Deve essere sempre >= 0.
     * - `azioniPossedute`: tiene traccia per ogni borsa le azioni possedute dall'operatore.
     *    Una mappa che associa ciascuna borsa alle azioni possedute dall'operatore in quella borsa:
     *   - Chiave (Borsa): Rappresenta una specifica borsa in cui l'operatore ha azioni.
     *   - Valore (SortedSet<Azione>): Insieme ordinato di azioni possedute dall'operatore nella borsa.
     * 
     * RI:
     * 1. `USED_NAMES`:
     *    - Deve contenere solo nomi univoci.
     *    - Non deve mai contenere valori null o stringhe vuote.
     * 
     * 2. `name`:
     *    - Non deve essere null.
     *    - Non deve essere una stringa vuota o contenere solo spazi bianchi.
     *    - Deve essere presente in `USED_NAMES`.
     * 
     * 3. `budget`:
     *    - Deve essere maggiore o uguale a 0.
     * 
     * 4. `azioniPossedute`:
     *    - Non deve essere null.
     *    - Ogni chiave della mappa (`Borsa`) non deve essere null.
     *    - Ogni valore associato a una chiave (`SortedSet<Azione>`) non deve essere null.
     *    - Ogni elemento del `SortedSet` (istanze di `Azione`) non deve essere null.
     *    - Le azioni presenti nella mappa devono esistere nella rispettiva borsa (coerenza con la classe `Borsa`).
     */
    // ------------------------------ Campi ---------------------------------
    /**
     * Insieme ordinato che tiene traccia di tutti i nomi Operatore utilizzati.
     */
    private static final SortedSet<String> USED_NAMES = new TreeSet<>();

    /**
     * Il nome univoco dell'operatore.
     */
    private final String name;

    /**
     * Il budget disponibile dell'operatore, utilizzato per acquistare azioni.
     */
    private int budget;

    /**
     * Mappa che rappresenta le azioni possedute dall'operatore, organizzate per borsa.
     * La chiave esterna è un'istanza di {@link Borsa}, mentre il valore è un {@link SortedSet}
     * che contiene le azioni possedute dall'operatore in quella borsa.
     */
    private final Map<Borsa, SortedSet<Azione>> azioniPossedute = new TreeMap<>();

    // --------------------------- Costruttore -----------------------------
    /**
     * Costruttore privato per la classe {@code Operatore}.
     * Inizializza un nuovo operatore con il nome specificato e un budget iniziale pari a 0.
     *
     * @param nome il nome univoco dell'operatore (non {@code null} e non vuoto)
     * 
     * @throws NullPointerException     se {@code nome} è {@code null}
     * @throws IllegalArgumentException se {@code nome} è vuoto o contiene solo spazi bianchi
     */
    private Operatore(String nome) {
        this.name = nome;
        this.budget = 0;
    }

    // ------------------------- Metodi Statici ----------------------------
    /**
     * Ottiene un'istanza di {@code Operatore} basata sul nome specificato.
     * Se il nome non è già utilizzato, viene creata una nuova istanza di {@code Operatore},
     * se invece è già stato utilizzato lancia una eccezione.
     *
     * @param name il nome univoco dell'operatore (non {@code null} e non vuoto)
     * @return una nuova istanza di {@code Operatore} con il nome specificato
     *
     * @throws NullPointerException     se {@code name} è {@code null}
     * @throws IllegalArgumentException se {@code name} è vuoto, contiene solo spazi bianchi o è già utilizzato
     */
    public static Operatore of(final String name) {
        if (Objects.requireNonNull(name, "Name must not be null.").isBlank())
          throw new IllegalArgumentException("Name must not be empty.");
        if (USED_NAMES.contains(name)) 
          throw new IllegalArgumentException("Name already used.");
        USED_NAMES.add(name);
        return new Operatore(name);
      }

    // ----------------------------- Getter ---------------------------------
    /**
     * Restituisce il nome dell'operatore.
     *
     * @return il nome dell'operatore
     */
    public String getNome() {
        return name;
    }

    /**
     * Restituisce il budget corrente dell'operatore.
     *
     * @return il budget dell'operatore
     */
    public int getBudget() {
        return budget;
    }

    /**
     * Questo metodo interroga la borsa per recupera la quantità di azioni possedute dall'operatore 
     * per una specifica azione in una determinata borsa. Se l'operatore non possiede 
     * l'azione richiesta nella borsa specificata, viene lanciata un'eccezione.
     *
     * @param azione l'azione per cui ottenere la quantità posseduta (non {@code null})
     * @param borsa la borsa in cui verificare la quantità di azioni possedute (non {@code null})
     * @return la quantità di azioni possedute per l'azione specificata nella borsa specificata
     *
     * @throws NullPointerException se {@code azione} o {@code borsa} sono {@code null}
     * @throws IllegalArgumentException se l'operatore non possiede la specifica azione 
     *                                  nella borsa indicata o se l'azione non è presente
     */
    public int getquantità(Azione azione, Borsa borsa) {
        Objects.requireNonNull(azione, "L'azione non può essere null.");
        Objects.requireNonNull(borsa, "La borsa non può essere null.");
        // Controllo se l'operatore possiede azioni nella borsa specificata
        SortedSet<Azione> azioniInBorsa = azioniPossedute.get(borsa);
        if (azioniInBorsa == null || !azioniInBorsa.contains(azione)) {
            throw new IllegalArgumentException("L'operatore non possiede azioni indicate borsa o l'azione non è presente.");
        }

        // Restituzione della quantità
        return borsa.getQuantitaAzioniPossedute(azione, this);
    }



    /**
     * Restituisce un iteratore sulle azioni possedute in tutte le borse.
     *
     * @return un {@link Iterator} che permette di iterare su tutte le azioni possedute dall'operatore. 
     */
    public Iterator<Azione> getAzioniPossedute() {
        List<Azione> azioni = new ArrayList<>();
        for (SortedSet<Azione> azioniInBorsa : azioniPossedute.values()) {
            azioni.addAll(azioniInBorsa); // Aggiungi tutte le azioni possedute per ogni borsa
        }
        return Collections.unmodifiableCollection(azioni).iterator();
    }

    /**
     * Calcola e restituisce il valore totale delle azioni possedute 
     * in una specifica borsa per una determinata azione. 
     * Il valore è ottenuto moltiplicando la quantità di azioni possedute 
     * per il prezzo corrente dell'azione.
     *
     * @param borsa la borsa di riferimento in cui verificare il valore delle azioni (non {@code null})
     * @param azione l'azione di cui si vuole calcolare il valore totale (non {@code null})
     * @return il valore totale delle azioni possedute, espresso come prodotto tra quantità e prezzo corrente
     *
     * @throws NullPointerException se {@code azione} o {@code borsa} sono {@code null}
     */
    public int getValoreAzioni(Borsa borsa, Azione azione) {
        Objects.requireNonNull(azione, "L'azione non può essere null.");
        Objects.requireNonNull(borsa, "La borsa non può essere null.");
        int prezzoCorrente=azione.getPrezzoCorrente();
        int quantita=borsa.getQuantitaAzioniPossedute(azione, this);
        return quantita*prezzoCorrente;
    }

    /**
     * Restituisce il valore totale di tutte le azioni possedute dall'operatore.
     *
     * @return il valore totale delle azioni possedute
     */
    public int getTotaleValoreAzioni() {
        int totale = 0;
        for (SortedSet<Azione> azioni : azioniPossedute.values()) {
           for (Azione azione : azioni) {
            Borsa borsa=azione.getBorsa();
            totale+=getValoreAzioni(borsa, azione);
           }       
        }
        return totale;
    }
    /**
     * Calcola e restituisce il capitale totale dell'operatore, 
     * che è la somma del budget attuale e del valore totale delle azioni possedute.
     *
     * @return il capitale totale dell'operatore, espresso come somma del budget e del valore delle azioni possedute
     */
    public int getCapitaleTotale(){
        return budget+getTotaleValoreAzioni();
    }
    // ------------------------- Operazioni ------------------------------
    /**
     * Incrementa il budget dell'operatore.
     *
     * @param amount l'importo da aggiungere al budget
     * @throws IllegalArgumentException se l'importo è negativo o pari a zero
     */
    public void deposita(int amount) {
        if (amount <= 0) 
            throw new IllegalArgumentException("L'importo deve essere positivo.");
        budget += amount;
    }

    /**
     * Riduce il budget dell'operatore.
     *
     * @param amount l'importo da prelevare dal budget
     * @throws IllegalArgumentException se l'importo è negativo, pari a zero o maggiore del budget disponibile
     */
    public void preleva(int amount) {
        if (amount <= 0 || amount > budget) 
            throw new IllegalArgumentException("Importo non valido o budget insufficiente.");
        budget -= amount;
    }

    /**
     * Permette a un operatore di acquistare un certo numero di azioni, 
     * aggiornando il budget e il portafoglio dell'operatore.
     *
     * L'allocazione delle azioni viene gestita dalla borsa utilizzando il metodo 
     * {@see Borsa#allocaAzioni(Operatore, Azione, int)}.
     *
     * Il metodo verifica che:
     * - l'azione non sia {@code null};
     * - l'importo fornito sia valido (maggiore di zero e non superiore al budget disponibile);
     * - il numero di azioni acquistabili sia calcolato correttamente in base all'importo fornito 
     *   e al prezzo corrente dell'azione.
     *
     * Il numero massimo di azioni acquistabili viene calcolato dividendo l'importo fornito 
     * per il prezzo corrente dell'azione. Solo un numero intero di azioni può essere acquistato, 
     * e l'eventuale resto rimane nel budget dell'operatore.
     *
     * Il portafoglio delle azioni possedute viene aggiornato. Se l'azione o la borsa non sono già presenti 
     * nel portafoglio, vengono aggiunte. Infine, il budget dell'operatore viene ridotto del costo totale 
     * delle azioni acquistate.
     *
     * @param azione l'azione da acquistare (non {@code null})
     * @param importo l'importo da investire per l'acquisto (maggiore di zero e non superiore al budget disponibile)
     * 
     * @throws NullPointerException se {@code azione} è {@code null}
     * @throws IllegalArgumentException se {@code importo <= 0} o se l'importo supera il budget disponibile
     */
    public void acquistaAzioni(Azione azione, int importo) {
        Objects.requireNonNull(azione, "L'azione non può essere null.");

        if (importo <= 0 || importo > budget) {
        throw new IllegalArgumentException("Importo non valida o budget insufficiente.");
        }
        int prezzoUnitario = azione.getPrezzoCorrente();
        int quantita=importo/prezzoUnitario;
        int costo=quantita*prezzoUnitario;
        Borsa borsa = azione.getBorsa();
        // controlla se la la allocazione è valida
        borsa.allocaAzioni(this, azione, quantita);
        // aggiorna la mappa azioniposseute
        SortedSet<Azione> azioniInBorsa = azioniPossedute.get(borsa);
        if (azioniInBorsa == null) {
            azioniInBorsa = new TreeSet<>();
            azioniPossedute.put(borsa, azioniInBorsa);
        }
        if (!azioniPossedute.get(borsa).contains(azione)){
            azioniPossedute.get(borsa).add(azione);
        }
        // aggiorna il budget
        budget -= costo;
    }
    

    /**
     * Permette a un operatore di vendere un certo numero di azioni, 
     * aggiornando il budget e il portafoglio dell'operatore.
     *
     * La deallocazione delle azioni viene gestita dalla borsa tramite il metodo 
     * {@see Borsa#deallocaAzioni(Operatore, Azione, int)}.
     *
     * Il metodo verifica che:
     * - l'azione non sia {@code null};
     * - la quantità di azioni da vendere sia maggiore di zero.
     *
     * Dopo la vendita, il portafoglio dell'operatore viene aggiornato:
     * - Se la quantità di azioni vendute corrisponde al totale delle azioni possedute, 
     *   l'azione viene rimossa dal portafoglio.
     * - Se non ci sono più azioni per una determinata borsa, la borsa viene rimossa dalla mappa delle azioni possedute.
     * Inoltre, il budget dell'operatore viene incrementato in base al ricavo della vendita, calcolato come il prodotto 
     * della quantità di azioni vendute per il prezzo corrente dell'azione.
     *
     * @param azione l'azione da vendere (non {@code null})
     * @param quantita il numero di azioni da vendere (maggiore di zero)
     *
     * @throws NullPointerException se {@code azione} è {@code null}
     * @throws IllegalArgumentException se {@code quantita <= 0}
     */
    public void vendiAzioni(Azione azione, int quantita) {
        Objects.requireNonNull(azione, "L'azione non può essere null.");
        if (quantita <= 0) {
            throw new IllegalArgumentException("La quantità da vendere deve essere maggiore di zero.");
        }
        Borsa borsa = azione.getBorsa();
        SortedSet<Azione> azioniInBorsa = azioniPossedute.getOrDefault(borsa, new TreeSet<>());
        int prezzoCorrente = azione.getPrezzoCorrente();    
        int ricavo = prezzoCorrente * quantita;
        // deallocazione delle azioni
        borsa.deallocaAzioni(this, azione, quantita);
        // aggiorna le azioni possedute
        if (borsa.getQuantitaAzioniPossedute(azione, this)==0) {
            azioniInBorsa.remove(azione);
            if (azioniInBorsa.isEmpty()) {
                azioniPossedute.remove(borsa);
            }
        }
        // aggiorna il budget
        budget += ricavo;
    }
 
    // ----------------------- Metodi Sovrascritti -------------------------

    @Override
    public int compareTo(Operatore other) {
        return name.compareTo(other.name);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Operatore other)) 
            return false;
        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
