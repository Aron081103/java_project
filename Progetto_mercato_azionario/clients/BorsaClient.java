/*

Copyright 2024 Massimo Santini

This file is part of "Programmazione 2 @ UniMI" teaching material.

This is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This material is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this file.  If not, see <https://www.gnu.org/licenses/>.

*/

package clients;
import java.util.Iterator;
import java.util.Scanner;
import java.util.SortedMap;
import java.util.TreeMap;

import borsanova.Azienda;
import borsanova.Borsa;
import borsanova.Borsa.Azione;
import borsanova.Operatore;
/** Client di test per alcune funzionalità relative alle <strong>borse</strong>. */
public class BorsaClient {

  /** . */
  private BorsaClient() {}

  /*-
   * Scriva un [@code main} che legge dal flusso in ingresso una sequenza di tre
   * gruppi di linee (separati tra loro dalla linea contenente solo --) ciascuno
   * della forma descritta di seguito:
   *
   *     nome_azienda nome_borsa numero prezzo_unitario
   *     ...
   *     --
   *     nome_operatore budget_iniziale
   *     ...
   *     --
   *     nome_operatore b nome_borsa nome_azienda prezzo_totale
   *     ... [oppure]
   *     nome_operatore s nome_borsa nome_azienda numero_azioni
   *
   * Assuma che i nomi non contengano spazi. Iqn base al contenuto del primo
   * blocco, quota le azioni delle aziende nelle borse secondo il numero e
   * prezzo unitario specificati, in base al secondo blocco crea gli operatori
   * specificati con il budget iniziale specificato e in base al terzo blocco
   * esegue le operazioni, a seconda che il carattere che segue il nome
   * dell'operatore sia:
   *
   * - b compra azioni (quotate nella borsa e dell'azienda specificata,
   *   impegnano il prezzo totale specificato),
   * - s vende azioni (quotate nella borsa e dell'azienda specificata, nel
   *   numero specificato).
   *
   * Osservi che l'acquisto può determinare un resto, nel caso in cui il prezzo
   * totale non sia un multiplo esatto del prezzo dell'azione; tale resto rimane
   * a disposizione dell'operatore per eventuali operazioni successive.
   *
   * Al termine della lettura il programma emette nel flusso d'uscita (una per
   * linea) l'elenco delle borse coinvolte (in ordine alfabetico), per ogni
   * borsa emette l'elenco delle azioni in essa quotate (in ordine alfabetico,
   * prefissate da -), e per ognuna di esse i nomi degli operatori e delle
   * quantità che ne possiedono (in ordine alfabetico, prefissati da =).
   */
  public static void main(String[] args) {
    SortedMap<String,Azienda> aziende=new TreeMap<>();
    SortedMap<String,Borsa> borse=new TreeMap<>();
    SortedMap<String,Operatore> operatori=new TreeMap<>();  
    try (Scanner scanner = new Scanner(System.in)) {
        // primo blocco: aziende e borse
        while (true) {
            String line = scanner.nextLine().trim();
            if (line.isBlank())continue;
            if (line.equals("--")) break;

            String[] parts = line.split("\\s+");
            if (parts.length != 4) {
               
                continue;
            }

            try {
                String nomeAzienda = parts[0];
                String nomeBorsa = parts[1];
                int numeroAzioni = Integer.parseInt(parts[2]);
                int prezzoUnitario = Integer.parseInt(parts[3]);
              if (!borse.containsKey(nomeBorsa)){
                  Borsa borsa=Borsa.of(nomeBorsa);
                  borse.put(nomeBorsa, borsa);
              }
              if (!aziende.containsKey(nomeAzienda)){
                  Azienda azienda= Azienda.of(nomeAzienda);
                  aziende.put(nomeAzienda, azienda);
              }
              Azienda azienda= aziende.get(nomeAzienda);
              Borsa borsa=borse.get(nomeBorsa);
              azienda.quotatiInBorsa(borsa, numeroAzioni, prezzoUnitario);
            } catch (NumberFormatException e) {
              System.err.println("Errore: Numero o prezzo non valido. Deve essere un numero intero positivo.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.err.println(e.getMessage());
            }
        }

        // secondo blocco: operatori e budget
        while (true) {
            String line = scanner.nextLine().trim();
            if (line.equals("--")) break;
            if (line.isBlank())continue;
            String[] parts = line.split("\\s+");
            if (parts.length != 2) {      
                continue;
            }

            try {
                String nomeOperatore = parts[0];
                int budgetIniziale = Integer.parseInt(parts[1]);
                Operatore operatore = Operatore.of(nomeOperatore);
                operatore.deposita(budgetIniziale);
                operatori.put(nomeOperatore, operatore);
            } catch (NumberFormatException e) {
              System.err.println("Errore: Numero o prezzo non valido. Deve essere un numero intero positivo.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.err.println(e.getMessage());
            }
        }
        // terzo blocco: operazioni (compra/vendi azioni)
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("--")) break;
            if (line.isBlank()) continue;

            String[] parts = line.split("\\s+");
            if (parts.length != 5) {                  
                continue;
            }

            try {
                String nomeOperatore = parts[0];
                char tipoOperazione = parts[1].charAt(0);
                String nomeBorsa = parts[2];
                String nomeAzienda = parts[3];

                Borsa borsa = borse.get(nomeBorsa);
                
                Azienda azienda = aziende.get(nomeAzienda);
                Operatore operatore = operatori.get(nomeOperatore);
                Azione azione = azienda.getAzione(borsa);
                switch (tipoOperazione) {
                    case 'b' -> {
                        // compra azioni
                        int prezzoTotale = Integer.parseInt(parts[4]);
                        if (prezzoTotale <= 0) {       
                            continue;
                        }   operatore.acquistaAzioni(azione, prezzoTotale);
                    }
                    case 's' -> {
                        // vendi azioni
                        int numeroAzioni = Integer.parseInt(parts[4]);
                        if (numeroAzioni <= 0) {
                           
                            continue;
                        }   operatore.vendiAzioni(azione, numeroAzioni);
                    }
                    default -> System.err.println("operazione non valida");
                }
               
            } catch (NumberFormatException e) {
                System.err.println("Errore: Valore numerico non valido nel terzo blocco.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    // Stampa i risultati
    for (Borsa borsa : borse.values()) {
        System.out.println(borsa.getNome()); // Stampa il nome della borsa
        Iterator<Azione> azioneIteratore = borsa.getAzioniDisponibili();
        while (azioneIteratore.hasNext()) {
            Azione azione=azioneIteratore.next();
            System.out.println("- " + azione.getNomeAzienda() + " " + azione.getQuantitaDisponibili());
            
            Iterator<Operatore> operatoriIteratore = borsa.getOperatoriPerAzione(azione);

            while (operatoriIteratore.hasNext()) {
                Operatore operatore = operatoriIteratore.next();
                int quantita = borsa.getQuantitaAzioniPossedute(azione, operatore);
                System.out.println("= " + operatore.getNome() + " " + quantita);
            }            
        }
    }
}
}
