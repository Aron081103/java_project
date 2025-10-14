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

import java.util.Scanner;
import java.util.SortedMap;
import java.util.TreeMap;

import borsanova.Azienda;
import borsanova.Borsa;
import borsanova.Borsa.Azione;
import borsanova.Operatore;

/** Client di test per alcune funzionalità relative alle <strong>borse</strong>. */
public class PoliticaPrezzoVocaliClient {

  /** . */
  private PoliticaPrezzoVocaliClient() {}

  /*-
   * Scriva un [@code main} che riceve come parametri sulla linea di comando
   *
   *      nome_borsa lettera nome_operatore budget_iniziale
   *
   * il secondo parametro è una lettera che determina la politica di prezzo
   * della borsa come segue: le azioni "coinvolte" sono quelle la cui azienda o
   * borsa hanno un nome che inizia per vocale o coincide (a meno di maiuscole o
   * minuscole) con tale lettera; la politica è che il prezzo delle azioni
   * "coinvolte" raddoppia se acquistate e viene diviso per due (ma senza
   * scendere mai sotto 1) se vendute.
   *
   * Il programma quindi procede esattamente come nel caso della classe
   * PoliticaPrezzoClient, ossia: legge dal flusso in ingresso una sequenza di
   * due gruppi di linee (separati tra loro dalla linea contenente solo --)
   * ciascuno della forma descritta di seguito:
   *
   *     nome_azienda numero prezzo_unitario
   *     ...
   *     --
   *     b nome_azienda prezzo_totale
   *     ... [oppure]
   *     s nome_azienda numero_azioni
   *
   * in base al contenuto del primo blocco, quota le azioni delle aziende
   * specificate nella borsa (definita dal primo parametro sulla linea di
   * comando) secondo il numero e prezzo unitario specificati, in base al
   * contenuto del secondo blocco — una volta creato un operatore (di nome
   * e budget iniziale specificati dal terzo e quarto parametro sulla
   * linea di comando) — esegue le operazioni a seconda che il carattere che
   * segue il nome dell'operatore sia:
   *
   * - b compra azioni (dell'azienda specificata, impegnano il prezzo totale
   *   specificato),
   * - s vende azioni (dell'azienda specificata, nel numero specificato).
   *
   * Al termine della lettura il programma emette nel flusso d'uscita l'elenco
   * delle azioni (in ordine alfabetico) seguite dal prezzo (separato da una
   * virgola).
   */
  public static void main(String[] args) {
        
        SortedMap<String,Azienda> aziende=new TreeMap<>(); 
    
        // Verifica argomenti
        if (args.length != 4) {
            System.err.println("Errore: Numero di argomenti non valido.");
            return;
        }

        String nomeBorsa = args[0];
        char lettera = args[1].charAt(0);
        String nomeOperatore= args[2];
        int budgetIniziale = Integer.parseInt(args[3]);
        Operatore operatore = Operatore.of(nomeOperatore);
        operatore.deposita(budgetIniziale);
        Borsa borsa = Borsa.of(nomeBorsa);
        borsa.setPoliticaVocali(lettera);
        try (Scanner scanner = new Scanner(System.in)) {
            // Primo blocco: lettura delle aziende
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.equals("--")) {
                    break;
                }

                try {
                    String[] parts = line.split(" ");
                    String nomeAzienda = parts[0];
                    int numeroAzioni = Integer.parseInt(parts[1]);
                    int prezzoUnitario = Integer.parseInt(parts[2]);
                    if (!aziende.containsKey(nomeAzienda)){
                        Azienda azienda= Azienda.of(nomeAzienda);
                        aziende.put(nomeAzienda, azienda);
                    }
                    Azienda azienda = aziende.get(nomeAzienda);
                    azienda.quotatiInBorsa( borsa, numeroAzioni, prezzoUnitario);
                } catch (NumberFormatException e) {
                    System.err.println("errore: Numero o prezzo non valido nel primo blocco.");
                } catch (IllegalArgumentException e) {
                    System.err.println(e.getMessage());
                }
            }

            // Secondo blocco: operazioni
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isBlank()) {
                    continue;
                }

                try {
                    String[] parts = line.split(" ");
                    char operazione = parts[0].charAt(0);
                    String nomeAzienda = parts[1];
                    Azienda azienda = aziende.get(nomeAzienda);

                    switch (operazione) {
                        case 'b' -> {
                            // Compra azioni
                            int prezzoTotale = Integer.parseInt(parts[2]);
                            Azione azione= azienda.getAzione(borsa);
                            
                            operatore.acquistaAzioni(azione, prezzoTotale);
                        }
                        case 's' -> {
                            // Vendi azioni
                            int numeroAzioni = Integer.parseInt(parts[2]);
                            operatore.vendiAzioni(azienda.getAzione(borsa), numeroAzioni);
                        }
                        default -> System.err.println("operazione non valida.");
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Errore: Valore numerico non valido nel secondo blocco.");
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.err.println(e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }

        // Stampa dei risultati
        for (Azienda azienda: aziende.sequencedValues()) {
            System.out.println(azienda.getAzione(borsa));
        }
    }
}
