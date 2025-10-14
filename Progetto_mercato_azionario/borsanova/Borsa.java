package borsanova;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Classe che rappresenta una Borsa, contenente azioni e aziende quotate. 
 * Consente operazioni di allocazione e gestione delle azioni per gli operatori.
 * Ogni borsa è caratterizzata da una politica di prezzo, che può determinare 
 * variazioni nei prezzi delle azioni in base a criteri specifici.
 */
public class Borsa implements Comparable<Borsa> {

    // ------------------------------ Campi ---------------------------------

    /*
     * AF:
     * - `USED_NAMES`: Rappresenta un insieme globale di nomi univoci utilizzati dalle borse.
     * - `name`: Il nome univoco della borsa.
     * - `AziendeQuotate`: tiene traccia delle aziende quotate nella borsa con la relativa azione emessa.
     *    è una mappa che associa a ciasuna azienda l'azione che viene emessa dalla borsa:
     *     - Chiave: l'azienda che si è quotata nella borsa.
     *     - Valore: l'azione che è stata emessa dalla borsa.
     * - `Allocazioni`: gestisce la quantità di azioni che vengono allocate a ogni operatore che effetua compravendite nella borsa.
     * - `PoliticaPrezzo`: segue un politica che gestisce le variazioni del prezzo delle azioni emesse.
     * 
     * RI:
     * 1. `USED_NAMES`:
     *    - Deve contenere solo nomi univoci.
     *    - Non deve mai contenere valori null o stringhe vuote.
     * 2. `name`:
     *    - Non deve essere null.
     *    - Non deve essere una stringa vuota o contenere solo spazi bianchi.
     *    - Deve essere presente in `USED_NAMES`.
     * 3. `AziendeQuotate`:
     *    - Non deve essere null.
     *    - Ogni chiave della mappa (`Azienda`) non deve essere null.
     *    - Ogni valore associato a una chiave (`Azione`) non deve essere null.
     * 4. `Allocazioni`:
     *    - non deve essere null
     * 5. `PoliticaPrezzo`:
     *    - non deve essere null. La borsa viene inizializzato con un politica predefinita (deafult).
     *    - la politica prezzo puo essere cambiata in qualsiasi momento.
     *    - il prezzo puo essere cambiato solo al momento di un acquisto o vendita.
     * 
     */

    /**
     * Insieme ordinato che tiene traccia di tutti i nomi delle borse già utilizzati.
     */
    private static final SortedSet<String> USED_NAMES = new TreeSet<>();

    /**
     * Il nome univoco della borsa. Non può essere modificato una volta assegnato.
     */
    private final String name;

    /**
     * Mappa ordinata che ha come chiave le aziende quotate in questa borsa e come valore l'azione che è stata emessa.
     * Ogni chiave è un'istanza di {@link Azienda}, mentre il valore associato è un'istanza di {@link Azione}.
     */
    private final SortedMap<Azienda, Azione> AziendeQuotate = new TreeMap<>();

    /**
     * Struttura che rappresenta le allocazioni delle azioni tra operatori.
     */
    private final Allocazione allocazioni = new Allocazione();

    /**
     * La politica di prezzo associata a questa borsa. 
     * Determina le variazioni dei prezzi delle azioni in base a criteri specifici.
     */
    private PoliticaPrezzo politicaPrezzo;

    // --------------------------- Costruttore -----------------------------

    /**
     * Costruttore privato per la classe brosa.
     * Inizializza la borsa con un nome e imposta la politica di prezzo predefinita.
     * 
     * @param nome il nome della borsa (non {@code null} e non vuoto)
     *        
     * @throws NullPointerException se {@code name} è {@code null}
     * @throws IllegalArgumentException se {@code name} è vuoto o è già stato utilizzato
     */
    private Borsa(String nome) {
        this.name = nome;
        this.politicaPrezzo=new PoliticaDefault();
    }

    // ------------------------- Metodi Statici ----------------------------
    /**
     * Ottiene un'istanza di {@link Borsa} basata sul nome fornito.
     * Se il nome non è gia stato utilizzato, crea una nuova istanza di borsa. 
     * Se un'istanza con lo stesso nome esiste già, viene sollevata un'eccezione.
     *
     * @param name il nome della borsa (non {@code null} e non vuoto)
     * 
     * @return l'istanza di {@link Borsa} corrispondente al nome fornito
     * 
     * @throws NullPointerException se {@code name} è {@code null}
     * @throws IllegalArgumentException se {@code name} è vuoto o è già stato utilizzato
     */
    public static Borsa of(final String name) {
        if (Objects.requireNonNull(name, "Name must not be null.").isBlank())
          throw new IllegalArgumentException("Name must not be empty.");
        if (USED_NAMES.contains(name)) 
          throw new IllegalArgumentException("Name already used.");
        USED_NAMES.add(name);
        return new Borsa(name);
      }

    /**
     * Classe che rappresenta un'Azione emessa da un'Azienda quotata in una Borsa.
     * solo la borsa puo emettere le azioni e quindi solo la borsa puo inizializzare le azioni.
     * riferimento: Stack Overflow
     */
public class Azione implements Comparable<Azione> {
    /*
    * AF:
    * - `borsa`: rappresenta la borsa in cui l'azione è quotata. È il contesto in cui questa azione viene negoziata.
    * - `azienda`: rappresenta l'azienda emittente da cui proviene l'azione. È l'entità proprietaria iniziale delle azioni.
    * - `disponibili`: rappresenta la quantità di azioni attualmente disponibili per la compravendita nella borsa. 
    *   Questo valore cambia dinamicamente in base alle operazioni di mercato (vendite e acquisti).
    * - `prezzoCorrente`: rappresenta il valore attuale di ogni azione. Può essere modificato dalla borsa in base a regole di mercato o politiche specifiche.
    * 
    * RI:
    * - `borsa`:
    *     - Non può essere `null`. Ogni azione deve essere associata a una borsa.
    * - `azienda`:
    *     - Non può essere `null`. Ogni azione deve essere associata a un'azienda emittente.
    * - `disponibili`:
    *     - Deve essere maggiore o uguale a zero (non può esserci una quantità negativa di azioni disponibili).
    *     - È inizializzato al valore stabilito dall'azienda al momento dell'emissione.
    *     - Può essere modificato solo dalla borsa in seguito a operazioni di compravendita.
    * - `prezzoCorrente`:
    *     - Deve essere strettamente maggiore di zero (un'azione non può avere prezzo nullo o negativo).
    *     - È inizializzato al valore stabilito dall'azienda al momento dell'emissione.
    *     - Può essere modificato solo dalla borsa, a seguito di operazionidi compravendita.
    */


    // ------------------------------ Campi ---------------------------------

    /**
     * Borsa in cui l'azione è emessa.
     */
    private final Borsa borsa;

    /**
     * Azienda da cui proviene l'azione.
     */
    private final Azienda azienda;

    /**
     * Numero di azioni disponibili.
     */
    private int disponibili;
        /**
     * Prezzo corrente della azione
     */
    private int prezzoCorrente;

    /**
     * Costruttore privato per la classe {@link Azione}, 
     * è privato per far in modo che solo Borsa possa inizializzare le azioni.
     * 
     * @param borsa la borsa in cui l'azione è stata emessa (non {@code null})
     * @param azienda l'azienda da cui proviene l'azione (non {@code null})
     * @param numeroAzioni il numero totale di azioni emesse (maggiore di 0)
     * @param prezzoUnitario il prezzo iniziale di ciascuna azione (maggiore di 0)
     * 
     * @throws IllegalArgumentException se {@code numeroAzioni <= 0} o {@code prezzoUnitario <= 0}
     * @throws NullPointerException se {@code borsa} o {@code azienda} sono {@code null}
     */
    private Azione( Borsa borsa, Azienda azienda, int numeroAzioni, int prezzoUnitario) {       
        if (numeroAzioni <= 0) {
            throw new IllegalArgumentException("Il numero totale di azioni deve essere maggiore di zero.");
        }
        Objects.requireNonNull(borsa, "La borsa non può essere null.");
        Objects.requireNonNull(azienda, "L'azienda non può essere null.");

        this.borsa = borsa;
        this.azienda = azienda;
        this.disponibili = numeroAzioni;
        this.prezzoCorrente=prezzoUnitario;
    }

    // ----------------------------- Getter di Azione ---------------------------------
    /**
     * Restituisce il nome dell'azione.
     *
     * @return il nome dell'azione
     */
    public String getNomeAzienda() {
        return azienda.getNome();
    }
    /**
     * Restituisce il nome della borsa in cui l'azione è quotata.
     *
     * @return il nome della borsa
     */
    public String getNomeBorsa(){
        return borsa.getNome();
    }

    /**
     * Restituisce la borsa in cui l'azione è quotata.
     *
     * @return la borsa in cui è quotata
     */
    public Borsa getBorsa() {
        return borsa;
    }

    /**
     * Restituisce l'azienda che ha emesso l'azione.
     *
     * @return l'azienda emittente
     */
    public Azienda getAzienda() {
        return azienda;
    }

    /**
     * Restituisce il numero totale di azioni disponibili.
     *
     * @return il numero totale di azioni
     */
    public int getQuantitaDisponibili() {
        return disponibili;
    }

    /**
     * Restituisce il prezzo corrente dell'azione.
     *
     * @return il prezzo corrente
     */
    public int getPrezzoCorrente() {
        return prezzoCorrente;
    }
     // ----------------------------- Setter di Azione ---------------------------------
     // i setter sono privati per far in modo che solo la borsa possa modificarli direttamente

    /**
     * Imposta il prezzo corrente dell'azione con il valore specificato.
     * 
     * @param prezzoAggiornato il nuovo prezzo corrente dell'azione (in unità di valuta).
     */
    private void setPrezzoCorrente(int prezzoAggiornato){
        if (prezzoAggiornato<=0){
            throw new IllegalArgumentException("il prezzo corrente non puo essere nullo o negativo");
        }
        prezzoCorrente=prezzoAggiornato;
    }
    /**
     * Aggiorna la quantità di azioni disponibili con il valore specificato.
     * 
     * @param quantita la nuova quantità disponibile di azioni (deve essere un valore non negativo).
     */
    private void setQuantitaDisponibile(int quantita){
        if (quantita<0){
            throw new IllegalArgumentException("La quantità di azioni da allocare deve essere positiva.");
        }
        disponibili=quantita;
    }
    // ----------------------- Metodi Sovrascritti -------------------------

    @Override
    public String toString() {
        return getNomeAzienda() + ", " + prezzoCorrente;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Azione other)) return false;
        return getNomeAzienda().equals(other.getNomeAzienda());
    }

    @Override
    public int hashCode() {
        return getNomeAzienda().hashCode();
    }

    @Override
    public int compareTo(Azione other) {
        return getNomeAzienda().compareTo(other.getNomeAzienda());
    }
}

/**
 * Rappresenta l'allocazione delle azioni per ogni operatore. 
 * Gestisce l'incremento e il decremento delle azioni allocate a ciascun operatore
 * e fornisce metodi per ottenere la quantità di azioni possedute da un operatore specifico.
 */
private class Allocazione {

     // ------------------------------ Campi ---------------------------------

    /**
     * Mappa che associa ad ogni azione un'altra mappa contenente gli operatori e la quantità di azioni allocate a ciascuno di essi.
     * La mappa esterna è ordinata per le azioni (in base all'ordinamento naturale di {@link Azione}),
     * mentre la mappa interna è ordinata per gli operatori (in base all'ordinamento naturale di {@link Operatore}).
     */
    private final Map<Azione, SortedMap<Operatore, Integer>> azioniAllocate= new TreeMap<>();

    /*
    * RI (Invariante di Rappresentazione):
    * - La mappa `azioniAllocate` non deve mai essere null.
    * - Nessuna chiave (`Azione`) nella mappa esterna deve essere null.
    * - Nessuna chiave (`Operatore`) o valore (quantità di azioni) nella mappa interna deve essere null.
    * - La quantità di azioni allocate (valore della mappa interna) deve essere sempre maggiore di zero.
    * - Se nessun operatore non possiede più azioni per una determinata azione, la corrispondente chiave (`Azione`) deve essere rimossa dalla mappa esterna.
    * - Se un operatore non possiede più azioni, deve essere rimosso dalla mappa interna.
    * - La mappa interna associata a una specifica `Azione` non deve mai essere null.
    */
    
    /**
     * Costruttore predefinito per la classe Allocazione.
     */
    private Allocazione(){     
    }
    
     // ------------------------------ Operazioni ---------------------------------
    /**
     * Incrementa la quantità di azioni allocate a un determinato operatore per una specifica azione.
     * Se l'operatore non possiede ancora azioni allocate per questa azione, viene creato un nuovo entry
     * nella mappa con la quantità specificata. Se l'operatore possiede già azioni, la quantità esistente
     * viene incrementata del valore specificato.
     *
     * @param azione l'azione per cui incrementare la quantità di azioni allocate (non {@code null})
     * @param operatore l'operatore a cui allocare le azioni (non {@code null})
     * @param quantita la quantità di azioni da allocare (deve essere maggiore di 0)
     *
     * @throws IllegalArgumentException se {@code quantita <= 0}
     *         (la quantità di azioni da allocare deve essere positiva)
     * @throws NullPointerException se {@code azione} o {@code operatore} sono {@code null}
     *         (l'azione e l'operatore non possono essere null)
     */
    private void Incrementa(Azione azione, Operatore operatore, int quantita) {
        if (quantita <= 0) {
            throw new IllegalArgumentException("La quantità di azioni da allocare deve essere maggiore di zero.");
        }
        
        SortedMap<Operatore, Integer> allocazioneOperatore = azioniAllocate.get(azione);
        
        if (allocazioneOperatore == null) {
            allocazioneOperatore = new TreeMap<>();
            azioniAllocate.put(azione, allocazioneOperatore);
        }
        
        if (allocazioneOperatore.containsKey(operatore)) {
            int azioniPrecedenti = allocazioneOperatore.get(operatore);
            allocazioneOperatore.put(operatore, azioniPrecedenti + quantita);
        } else {
            allocazioneOperatore.put(operatore, quantita);
        }
    }

    /**
     * Decrementa la quantità di azioni allocate a un determinato operatore.
     * Se la quantità di azioni allocate per l'operatore è uguale a quella che si vuole decurtare,
     * l'operatore viene rimosso dalla mappa.
     * Se l'allocazione per l'azione è vuota dopo il decremento, l'azione viene rimossa dalla mappa principale.
     * 
     * @param azione l'azione per cui decrementare la quantità di azioni (non {@code null})
     * @param operatore l'operatore a cui sono allocate le azioni (non {@code null})
     * @param quantita la quantità di azioni da decurtare (maggiore di 0)
     * 
     * @throws IllegalArgumentException se la quantità da decurtare è maggiore di quella allocata
     * @throws NullPointerException se azione è {@code null} o operatore è {@code null}
     */
    private void decrementa(Azione azione, Operatore operatore, int quantita) {
        SortedMap<Operatore, Integer> allocazioneOperatore = azioniAllocate.get(azione);
        
        if (allocazioneOperatore == null || !allocazioneOperatore.containsKey(operatore)) {
            throw new IllegalArgumentException("Operatore non trovato per questa azione.");
        }
        
        int allocate = allocazioneOperatore.get(operatore);
        
        if (allocate < quantita) {
            throw new IllegalArgumentException("Non ci sono abbastanza azioni allocate per questo operatore.");
        }
        
        if (allocate == quantita) {
            allocazioneOperatore.remove(operatore);
            
            if (allocazioneOperatore.isEmpty()) {
                azioniAllocate.remove(azione);
            }
        } else {
            allocazioneOperatore.put(operatore, allocate - quantita);
        }
    }

    // ------------------------- Getter di Allocazione -------------------------

    /**
     * Restituisce la quantità di azioni possedute da un operatore per una determinata azione.
     * Se l'operatore non possiede azioni per questa azione, viene restituito {@code 0}.
     * 
     * @param azione l'azione per la quale ottenere la quantità di azioni (non {@code null})
     * @param operatore l'operatore per il quale ottenere la quantità di azioni (non {@code null})
     * @return la quantità di azioni possedute dall'operatore per l'azione
     * @throws NullPointerException se azione è {@code null} o operatore è {@code null}
     */
    private int getAzioniPossedute(Azione azione, Operatore operatore) {
        return azioniAllocate.getOrDefault(azione, Collections.emptySortedMap()).getOrDefault(operatore, 0);
    }

    /**
     * Restituisce un iteratore sugli operatori che possiedono azioni di una determinata azione.
     * Se non ci sono operatori che possiedono azioni per questa azione, viene restituito un iteratore vuoto.
     * 
     * @param azione l'azione per la quale ottenere gli operatori (non {@code null})
     * @return un iteratore sugli operatori che possiedono azioni per l'azione
     * @throws NullPointerException se azione è {@code null}
     */
    private Iterator<Operatore> getOperatori(Azione azione) {
        SortedMap<Operatore, Integer> allocazioneOperatore = azioniAllocate.get(azione);   
        if (allocazioneOperatore == null) {
            return Collections.emptyIterator();  
        }
        return Collections.unmodifiableCollection(allocazioneOperatore.keySet()).iterator();  
    }
}

    // ----------------------------- Getter di borsa ---------------------------------
    /**
     * Restituisce il nome della borsa.
     *
     * @return il nome della borsa
     */
    public String getNome() {
        return name;
    }

    /**
     * Restituisce un iteratore sulle azioni emesse dalla borsa.
     *
     * @return un {@link Iterator} che permette di iterare sulle azioni emesse dalla borsa
     */
    public Iterator<Azione> getAzioniDisponibili() {
        return Collections.unmodifiableCollection(AziendeQuotate.values()).iterator();
    }
    /**
     * Restituisce un iteratore sulle aziende quotate nella borsa.
     *
     * @return un {@link Iterator} che permette di iterare sulle aziende quotate nella borsa
     */
    public Iterator<Azienda> getAziendeQuotate() {
        return Collections.unmodifiableCollection(AziendeQuotate.keySet()).iterator();
    }

    /**
     * Restituisce la quantità di azioni possedute da un operatore specifico per una determinata {@link Azione}.
     *
     * @param azione l'azione per cui ottenere la quantità posseduta (non {@code null})
     * @param operatore l'operatore di cui ottenere la quantità posseduta (non {@code null})
     * @return la quantità di azioni possedute dall'operatore, oppure 0 se l'operatore non possiede azioni per quella azione
     * @throws NullPointerException se {@code azione} o {@code operatore} sono {@code null}
     */
    public int getQuantitaAzioniPossedute(Azione azione, Operatore operatore) {
        Objects.requireNonNull(azione, "L'azione non può essere null.");
        Objects.requireNonNull(operatore, "L'operatore non può essere null.");
    
        return allocazioni.getAzioniPossedute(azione, operatore);
    }
    /**
     * Restituisce un iteratore sugli operatori a cui sono state allocate delle azioni di una specifica {@link Azione}.
     * Se non ci sono operatori che possiedono l'azione, viene restituito un iteratore vuoto.
     * 
     * @param azione l'azione per cui ottenere gli operatori (non {@code null})
     * @return un iteratore sugli operatori che possiedono l'azione specificata
     * @throws NullPointerException se {@code azione} è {@code null}
     */
    public Iterator<Operatore> getOperatoriPerAzione(Azione azione) {
        Objects.requireNonNull(azione, "L'azione non può essere null.");
        return allocazioni.getOperatori(azione);
    }
    // ------------------------- Operazioni ------------------------------

    /**
     * Emette una nuova azione per un'azienda nella borsa e la registra.
     * Crea una nuova istanza di {@link Azione} per rappresentare l'emissione,
     * e aggiunge l'aziende e l'azione emessa in AziendeQuotate.
     * 
     * @param azienda l'azienda che emette le azioni (non {@code null})
     * @param numeroAzioni il numero totale di azioni emesse (maggiore di zero)
     * @param prezzoUnitario il prezzo iniziale per ciascuna azione (maggiore di zero)
     * @return l'istanza di {@link Azione} appena emessa e registrata
     *
     * @throws IllegalArgumentException se {@code numeroAzioni <= 0} o {@code prezzoUnitario <= 0}
     * @throws NullPointerException se {@code azienda} è {@code null}
     */
    public Azione emettiAzione(Azienda azienda, int numeroAzioni, int prezzoUnitario) {  
        Objects.requireNonNull(azienda, "L'azienda non può essere null.");
        if (numeroAzioni <= 0 || prezzoUnitario <= 0) {
            throw new IllegalArgumentException("Il numero di azioni e il prezzo unitario devono essere maggiori di zero.");
        }
        Azione azione = new Azione(this, azienda, numeroAzioni,prezzoUnitario);
        AziendeQuotate.put(azienda, azione); 
        return azione;
    }

     /**
     * Questo metodo controlla che l'allocazione sia valida e se è valida procede con la allocazione 
     * che viene gestita dalla class operazione @see {Allocazione#incrementa(Operatore, Azione, int)}
     *  
     * Dopo l'allocazione, la quantità di azioni disponibili viene aggiornata, e il prezzo corrente 
     * dell'azione viene ricalcolato secondo la politica di prezzo configurata per la borsa.
     * 
     * @param operatore l'operatore a cui assegnare le azioni (non {@code null})
     * @param azione l'azione da allocare (non {@code null})
     * @param quantita il numero di azioni da allocare (deve essere maggiore di 0)
     * 
     * @throws NullPointerException se {@code operatore} o {@code azione} sono {@code null}
     * @throws IllegalArgumentException se {@code quantita <= 0}, 
     *         se non ci sono azioni sufficienti disponibili per l'allocazione,
     *         o se l'azione non è emessa dalla borsa
     */
    public void allocaAzioni(Operatore operatore, Azione azione, int quantita) {
        Objects.requireNonNull(operatore, "L'operatore non può essere null.");
        Objects.requireNonNull(azione, "L'azione non può essere null.");
        if (!AziendeQuotate.containsKey(azione.getAzienda())){
            throw new IllegalArgumentException("l'azione non è stata emessa dalla borsa");
        }
        if (quantita <= 0) {
            throw new IllegalArgumentException("La quantità di azioni da allocare deve essere positiva.");
        }
        int disponibili= azione.getQuantitaDisponibili();
        if (disponibili < quantita) {
            throw new IllegalArgumentException("Numero insufficiente di azioni disponibili.");
        }
 
        allocazioni.Incrementa(azione, operatore, quantita);
        // aggiorna il prezzo e la disponibilità
        azione.setQuantitaDisponibile(azione.getQuantitaDisponibili()-quantita);
        azione.setPrezzoCorrente(politicaPrezzo.aggiornaPrezzoAcquisto(azione,quantita));  
       
    }

    /**
     * Questo metodo verifica la validità della deallocazione, se è valida allora si proceda con il 
     * decremento delle azioni possedute da un operatre, altrimenti viene sollevata una eccezione.
     * 
     * dopo la allocazione, la quantita di azioni disponibili viene aggiornata e il prezzo viene
     * ricarlcolato a seconda della politica prezzo applicata.
     *
     * @param operatore l'operatore da cui ritirare le azioni (non {@code null})
     * @param azione l'azione da ritirare (non {@code null})
     * @param quantita il numero di azioni da ritirare (deve essere positivo)
     * 
     * @throws IllegalArgumentException se la quantità di azioni da deallocare è zero o negativa,
     *         o se l'operatore non possiede un numero sufficiente di azioni per la deallocazione
     * @throws NullPointerException se l'operatore o l'azione sono {@code null}
     */
    public void deallocaAzioni(Operatore operatore, Azione azione, int quantita) {
        // controlli pre-condizione
        Objects.requireNonNull(operatore, "L'operatore non può essere null.");
        Objects.requireNonNull(azione, "L'azione non può essere null.");
        if (!AziendeQuotate.containsKey(azione.getAzienda())){
            throw new IllegalArgumentException("l'azione non è stata emessa dalla borsa");
        }
        int possedute =allocazioni.getAzioniPossedute(azione, operatore);
        if (possedute < quantita) {
            throw new IllegalArgumentException("Numero insufficiente di azioni possedute.");
        }

        if (quantita <= 0) {
            throw new IllegalArgumentException("La quantità di azioni da allocare deve essere positiva.");
        }
        allocazioni.decrementa(azione, operatore, quantita);
        // aggiornamento della disponibilità e prezzo della azione
        azione.setQuantitaDisponibile(azione.getQuantitaDisponibili()+quantita);
        azione.setPrezzoCorrente(politicaPrezzo.aggiornaPrezzoVendita(azione,quantita));
    }

    // ----------------------- Set Politica prezzo -------------------------
    /**
     * Imposta la politica di incremento costante per il prezzo delle azioni.
     *
     * @param costante il valore di incremento da applicare al prezzo (deve essere maggiore di zero)
     * @throws IllegalArgumentException se {@code costante <= 0}
     */
    public void setPoliticaIncrementoCostante(int costante){
        if (costante <= 0) {
            throw new IllegalArgumentException("Il valore dell'incremento costante deve essere maggiore di zero.");
        }
        this.politicaPrezzo = new PoliticaIncrementoCostante(costante);
    }

    /**
     * Imposta la politica di decremento costante per il prezzo delle azioni.
     *
     * @param costante il valore di decremento da applicare al prezzo (deve essere maggiore di zero)
     * @throws IllegalArgumentException se {@code costante <= 0}
     */
    public void setPoliticaDecrementoCostante(int costante){
        if (costante <= 0) {
            throw new IllegalArgumentException("Il valore del decremento costante deve essere maggiore di zero.");
        }
        this.politicaPrezzo = new PoliticaDecrementoCostante(costante);
    }
    /**
     * Imposta una politica di variazione costante per il prezzo delle azioni.
     *
     * @param costante il valore della variazione costante che determina l'incremento o il decremento
     *                 del prezzo delle azioni (deve essere maggiore di zero)
     * @throws IllegalArgumentException se {@code costante} è minore o uguale a zero
     */
    public void sePoliticaVariazioneCostate(int costante){
        if (costante <= 0) {
            throw new IllegalArgumentException("Il valore del decremento costante deve essere maggiore di zero.");
        }
        this.politicaPrezzo = new PoliticaVariazioneCostante(costante);
    }
    /**
     * Imposta la politica di soglia per il prezzo delle azioni.
     *
     * @param soglia il valore della soglia che attiva la modifica del prezzo (deve essere maggiore di zero)
     * @throws IllegalArgumentException se {@code soglia <= 0}
     */
    public void setPoliticaSoglia(int soglia){
        if (soglia <= 0) {
            throw new IllegalArgumentException("Il valore della soglia deve essere maggiore di zero.");
        }
        this.politicaPrezzo = new PoliticaSoglia(soglia);
    }
    /**
     * Imposta la politica basata sulle vocali e lettera per il prezzo delle azioni.
     *
     * @param lettera la lettera che influisce sul prezzo delle azioni (deve essere una lettera dell'alfabeto)
     * @throws IllegalArgumentException se {@code lettera} non è una lettera dell'alfabeto
     */
    public void setPoliticaVocali(char lettera){
        if (!Character.isLetter(lettera)) {
            throw new IllegalArgumentException("Il carattere deve essere una lettera.");
        }
        this.politicaPrezzo=new PoliticaVocali(lettera);
    }
    // ----------------------- Metodi Sovrascritti -------------------------
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Borsa other)) return false;
        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public int compareTo(Borsa other) {
        return name.compareTo(other.name);
    }
}
