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
import java.util.TreeSet;

import borsanova.Azienda;
import borsanova.Borsa;
import borsanova.Borsa.Azione;
/** Client di test per alcune funzionalità relative alle <strong>azioni</strong>. */
public class AzioneClient {

  /** . */
  private AzioneClient() {}

  /*-
   * Scriva un [@code main} che, ricevuto un nome di borsa come parametro sulla
   * linea di comando, legge dal flusso in ingresso una sequenza di linee della
   * forma
   *
   *     nome_azienda numero prezzo_unitario
   *
   * e dopo aver quotato l'azienda nella borsa specificata come parametro
   * produce le azioni quotate emettendo per ciascuna di esse, nel flusso
   * d'uscita, il nome dell'azienda (in ordine alfabetico) seguito da prezzo e
   * numero (separati da virgole). Assuma che il nome dell'azienda non contenga
   * spazi.
   */
  public static void main(String[] args) {
        
    if (args.length != 1) {
        System.exit(1);
    }

    Borsa borsa = Borsa.of(args[0]);
    TreeSet<Azione> azioni = new TreeSet<>(); 

    try (Scanner scanner = new Scanner(System.in)) {
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+");
            if (parts.length != 3) {
                continue;
            }

            try {
                String nomeAzienda = parts[0];
                int numeroAzioni = Integer.parseInt(parts[1]);
                int prezzoUnitario = Integer.parseInt(parts[2]);

                if (numeroAzioni <= 0 || prezzoUnitario <= 0) {
                    continue;
                }

                Azienda azienda = Azienda.of(nomeAzienda);
                azienda.quotatiInBorsa(borsa, numeroAzioni, prezzoUnitario);
                Azione azione = azienda.getAzione(borsa);
                azioni.add(azione);

            } catch (NumberFormatException e) {
                System.err.println("Errore: Numero o prezzo non valido. Deve essere un numero intero positivo.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.err.println("Errore: " + e.getMessage());
            }
        }
    }

    // Stampa tutte le azioni presenti
    for (Azione azione : azioni) {
        System.out.println(azione + ", " + azione.getQuantitaDisponibili());
    }
}
}
