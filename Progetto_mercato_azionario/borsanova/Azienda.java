package borsanova;

import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import borsanova.Borsa.Azione;

/**
 * Classe che rappresenta un'Azienda che può decidere di quotarsi in una o più borse stabilendo la quantità
 * e il prezzo unitario delle azioni.
 * 
 */
public class Azienda implements Comparable<Azienda> {
    /*
     * AF:
     * - name: il nome dell'azienda
     * - borseQuotate: rappresenta una mappa che associa le borse in cui l'azienda si quota
     *                 all'azione che è stata emessa dalla borsa. 
     * - USED_NAMES: tiene traccia di tutti i nomi di aziende utilizzati, garantendo che ciascun nome sia unico.
     * 
     * RI:
     * - name != null && name non è vuoto o composto solo da spazi.
     * - name è unico all'interno del sistema: USED_NAMES.contains(name).
     * - borseQuotate != null.
     * - Per ogni chiave-valore (borsa, azione) in borseQuotate:
     *   - borsa != null.
     *   - azione != null.
     * - Per ogni istanza di Azienda, name deve essere incluso in USED_NAMES.
     * - borseQuotate non deve mai contenere una borsa duplicata. una aziende puo quotarsi in una specifica borsa al più una volta
     */

    // ------------------------------ Campi ---------------------------------
    /**
     * Insieme ordinato che tiene traccia di tutti i nomi delle aziende utilizzati.
     */
    private static final SortedSet<String> USED_NAMES = new TreeSet<>();

    /**
     * Nome dell'azienda.
     */
    private final String name;

    /**
     * Mappa la cui chiave rappresenta le borse in cui l'azienda è quotata e
     * come valore l'azione che è stata emessa da quella borsa. Le chiavi vengono 
     * tenute in ordine alfabetico per borsa.
     */
    private final SortedMap<Borsa, Azione> borseQuotate = new TreeMap<>();

    // --------------------------- Costruttore -----------------------------
    /**
     * Costruttore privato della classe Azienda.
     *
     * @param nome il nome dell'azienda
     * @throws NullPointerException     se {@code nome} è {@code null}
     * @throws IllegalArgumentException se {@code nome} è vuoto
     */
    private Azienda(String nome) {
        this.name = nome;
    }

    // ------------------------- Metodi Statici ----------------------------
    /**
     * Ottiene un'istanza di {@link Azienda} corrispondente al nome specificato. 
     * Se il nome fornito non esiste, ne viene creata una nuova e 
     * aggiunta all'insieme dei nomi gia usati {@code USED_NAMES}, se esiste già,
     * lancia una eccezione.
     *
     * @param name il nome dell'azienda da creare
     * @return l'istanza di {@code Azienda} corrispondente al nome fornito
     * @throws NullPointerException     se {@code name} è {@code null}
     * @throws IllegalArgumentException se {@code name} è vuoto, contiene solo spazi o è già utilizzato
     */
    public static Azienda of(final String name) {
        if (Objects.requireNonNull(name, "Name must not be null.").isBlank()) {
            throw new IllegalArgumentException("Name must not be empty.");
        }
        if (USED_NAMES.contains(name)) {
            throw new IllegalArgumentException("Name already used.");
        }
        USED_NAMES.add(name);
        return new Azienda(name);
    }

    // ----------------------------- Getter ---------------------------------
    /**
     * Restituisce il nome dell'azienda.
     *
     * @return il nome dell'azienda
     */
    public String getNome() {
        return name;
    }

    /**
     * Restituisce un iteratore sulle borse in cui l'azienda è quotata.
     *
     * @return un {@link Iterator} che consente di iterare sulle borse in cui
     *         l'azienda è quotata
     */
    public Iterator<Borsa> getBorse() {
        return Collections.unmodifiableCollection(borseQuotate.keySet()).iterator();
    }

    /**
     * Restituisce l'azione emessa dall'azienda in una specifica borsa.
     *
     * @param borsa la borsa di cui si vuole ottenere l'azione associata (non {@code null})
     * @return l'azione associata alla borsa specificata, oppure {@code null} se l'azienda
     *         non è quotata in quella borsa
     * @throws NullPointerException se {@code borsa} è {@code null}
     */
    public Azione getAzione(Borsa borsa) {
        Objects.requireNonNull(borsa, "La borsa non può essere null.");
        return borseQuotate.get(borsa);
    }

    // ------------------------- Operazioni ------------------------------
    /**
     * Quota l'azienda nella borsa specificata, che provvederà a emettere il numero totale 
     * e il prezzo iniziale delle azioni {@see emettiAzione#Borsa}. La mappa {@code borseQuotate} 
     * verrà aggiornata con la relativa borsa e l'azione emessa.
     *
     * @param borsa           la borsa in cui emettere l'azione (non {@code null})
     * @param numeroAzioni    il numero totale di azioni da emettere (maggiore di 0)
     * @param prezzoUnitario  il prezzo iniziale di ciascuna azione (maggiore di 0)
     *
     * @throws IllegalArgumentException se {@code numeroAzioni <= 0} o {@code prezzoUnitario <= 0}
     * @throws IllegalStateException    se l'azienda è già quotata nella borsa specificata
     * @throws NullPointerException     se {@code borsa} è {@code null}
     */
    public void quotatiInBorsa(Borsa borsa, int numeroAzioni, int prezzoUnitario) {
        Objects.requireNonNull(borsa, "La borsa non può essere null.");
        if (numeroAzioni <= 0 || prezzoUnitario <= 0) {
            throw new IllegalArgumentException("Numero di azioni e prezzo devono essere positivi.");
        }
        if (borseQuotate.containsKey(borsa)) {
            throw new IllegalStateException("Azienda già quotata in questa borsa.");
        }   
        Azione azione = borsa.emettiAzione(this, numeroAzioni, prezzoUnitario);
        Objects.requireNonNull(azione, "L'azione non può essere null.");
        borseQuotate.put(borsa, azione);
    }

    // ----------------------- Metodi Sovrascritti -------------------------
    @Override
    public int compareTo(Azienda other) {
        return name.compareTo(other.name);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Azienda other)) {
            return false;
        }
        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
