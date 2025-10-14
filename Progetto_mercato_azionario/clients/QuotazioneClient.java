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
/** Client di test per alcune funzionalità relative alle <strong>quotazioni</strong>. */
public class QuotazioneClient {

  /** . */
  private QuotazioneClient() {}

  /*-
   * Scriva un {@code main} che legge dal flusso di ingresso una sequenza di
   * linee della forma
   *
   *    nome_azienda nome_borsa quantità prezzo
   *
   * Assuma che i nomi non contengano spazi. Dopo aver quotato le aziende nelle
   * borse emette nel flusso d'uscita
   *
   * - per ciascuna azienda, l'elenco delle borse in cui è quotata, poi
   * - per ciascuna borsa, l'elenco di aziende in essa quotate;
   *
   * I nomi delle borse e delle aziende devono essere uno per linea, in ordine
   * alfabetico; i nomi di borsa nel primo elenco e i azienda nel secondo devono
   * essere prefissati da "- ".
   */
  public static void main(String[] args) {
    SortedMap<String,Azienda> aziende=new TreeMap<>();
   SortedMap<String,Borsa> borse=new TreeMap<>();
     try (Scanner scanner = new Scanner(System.in)) {
         while (scanner.hasNextLine()) {
             String linea = scanner.nextLine().trim();
             if (linea.isBlank()) {
                 continue;
             }      
             String[] dati = linea.split("\\s+");
             if (dati.length != 4) {        
                 continue;
             }      
             String nomeAzienda = dati[0];
             String nomeBorsa = dati[1];
             int quantita;
             int prezzo;      
               quantita = Integer.parseInt(dati[2]);
               prezzo = Integer.parseInt(dati[3]);         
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
               azienda.quotatiInBorsa(borsa, quantita, prezzo);
       }
     } catch (IllegalArgumentException | IllegalStateException e) {
       System.err.println(e.getMessage());
       }
     // stampa dei risultati
     for (Azienda azienda : aziende.values()) {
        System.out.println(azienda.getNome());
        Iterator<Borsa> iteratoreBorse = azienda.getBorse();
        
        while (iteratoreBorse.hasNext()) { 
            Borsa borsa = iteratoreBorse.next();
            System.out.println("- " + borsa.getNome());
        }
    }
      for (Borsa borsa : borse.values()) {
          System.out.println(borsa.getNome());
          Iterator<Azione> azioneIteratore = borsa.getAzioniDisponibili();
          while (azioneIteratore.hasNext()) {
              Azione azione=azioneIteratore.next();
              System.out.println("- "+azione.getNomeAzienda());
          }
      }
   }
}
