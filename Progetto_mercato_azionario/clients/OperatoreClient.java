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
/** Client di test per alcune funzionalità relative agli <strong>operatori</strong>. */
public class OperatoreClient {

  /** . */
  private OperatoreClient() {}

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
   *     ... [oppure]
   *     nome_operatore d valore
   *     ... [oppure] nome_operatore w valore
   *
   * Assuma che i nomi non contengano spazi. In base al contenuto del primo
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
   * - d deposita denaro (secondo il valore specificato),
   * - w preleva denaro (secondo il valore specificato).
   *
   * Osservi che l'acquisto può determinare un resto, nel caso in cui il prezzo
   * totale non sia un multiplo esatto del prezzo dell'azione; tale resto rimane
   * a disposizione dell'operatore per eventuali operazioni successive.
   *
   * Al termine della lettura il programma emette nel flusso d'uscita l'elenco
   * degli operatori coinvolti (in ordine alfabetico) ciascuno dei quali seguito
   * (sulla stessa linea e separato da virgole) dal suo budget finale e dalla
   * somma del valore delle azioni che possiede, ogni operatore è poi seguito
   * dall'elenco delle azioni che possiede, ciascuna azione va descritta
   * emettendo il nome della borsa (in ordine alfabetico, preceduto da -)
   * seguito da quello dell'azienda e dal numero di azioni possedute (separati
   * da virgole).
   */
  public static void main(String[] args) {
    SortedMap<String,Azienda> aziende=new TreeMap<>();
SortedMap<String,Borsa> borse=new TreeMap<>();
SortedMap<String,Operatore> operatori=new TreeMap<>();  
try (Scanner scanner = new Scanner(System.in)) {
// primo blocco: aziende e borse
while (scanner.hasNextLine()) {
  String line = scanner.nextLine();
  if (line.equals("--")) break;
  if (line.isBlank())continue;
  try {
      String[] parts = line.split(" ");
      if (parts.length != 4) {
          continue;
      }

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
      System.err.println("Errore: Valore numerico non valido nel secondo blocco.");
  } catch (IllegalArgumentException | IllegalStateException e) {
      System.err.println(e.getMessage());
  }
}

// Seconda sezione: operatori e budget
while (scanner.hasNextLine()) {
  String line = scanner.nextLine();
  if (line.equals("--")) break;
  if (line.isBlank())continue;
  try {
      String[] parts = line.split(" ");
      if (parts.length != 2) {
          continue;
      }

      String nomeOperatore = parts[0];
      int budgetIniziale = Integer.parseInt(parts[1]);
      Operatore operatore = Operatore.of(nomeOperatore); 
      operatore.deposita(budgetIniziale);               
      operatori.put(nomeOperatore, operatore);
     //System.out.println(operatore.getBudget());
  } catch (NumberFormatException e) {
      System.err.println("Errore: Valore numerico non valido nel secondo blocco.");
  } catch (IllegalArgumentException | IllegalStateException e) {
      System.err.println(e.getMessage());
  }
}

// terzo blocco: operazioni
while (scanner.hasNextLine()) {
  String line = scanner.nextLine();
  if (line.equals("--")) break;
  if (line.isBlank())continue;
  try {
      String[] parts = line.split(" ");
      if (parts.length < 3) {
         continue;
      }

      String nomeOperatore = parts[0];
      char operazione = parts[1].charAt(0);
      Operatore operatore = operatori.get(nomeOperatore);

      switch (operazione) {
          case 'b' ->  { // Compra azioni
              if (parts.length != 5) {
                  continue;
              }                   
              int prezzoTotale = Integer.parseInt(parts[4]);
              
              String nomeBorsa = parts[2];
              String nomeAzienda = parts[3];
              Borsa borsa = borse.get(nomeBorsa);
                    
              Azienda azienda = aziende.get(nomeAzienda);
              
              Azione azione = azienda.getAzione(borsa);
              operatore.acquistaAzioni(azione, prezzoTotale);
              
          }
          case 's' ->  { // Vende azioni
              if (parts.length != 5) {
                  continue;
              }
              int numeroAzioni = Integer.parseInt(parts[4]);
              String nomeBorsa = parts[2];
              String nomeAzienda = parts[3];
              Borsa borsa = borse.get(nomeBorsa);
                    
              Azienda azienda = aziende.get(nomeAzienda);
              Azione azione = azienda.getAzione(borsa);
              operatore.vendiAzioni(azione, numeroAzioni);
          }
          case 'd' ->  { // Deposita denaro
              if (parts.length != 3) {
                  continue;
              }
              int valore = Integer.parseInt(parts[2]);
              operatore.deposita(valore);
          }
          case 'w' ->  { // Preleva denaro
              if (parts.length != 3) {
                  continue;
              }
              int valore = Integer.parseInt(parts[2]);
              operatore.preleva(valore);
          }
          
      }
  } catch (NumberFormatException e) {
      System.err.println("Errore: Valore numerico non valido nel secondo blocco.");
  } catch (IllegalArgumentException | IllegalStateException e) {
      System.err.println(e.getMessage());
  }
}
}
// stampa dei risultati
for (Operatore operatore : operatori.values()) {      
  System.out.println(operatore.getNome() + ", " + operatore.getBudget() + ", " + operatore.getTotaleValoreAzioni());
               
    Iterator<Azione> iteratoreAzioni = operatore.getAzioniPossedute();

    while (iteratoreAzioni.hasNext()) {    
        Azione azione = iteratoreAzioni.next();
        int quantita= operatore.getquantità(azione, azione.getBorsa());
        System.out.println("- "+azione.getBorsa().getNome()+", "+azione.getNomeAzienda()+", "+quantita); 
    }
  
}

}
}
