
import java.util.ArrayList;
import java.util.Iterator;
public class biblioteca {
    ArrayList<libro> listaLibri;
    ArrayList<utente> listaUtenti;

    biblioteca() {
       this.listaLibri = new ArrayList<>();
        this.listaUtenti = new ArrayList<>(); 
    }

    public void aggiungiLibro(libro l){
        if (listaLibri.contains(l)){
            System.out.println("libro già in catalogo");
            return;
        }
        listaLibri.add(l);
        System.out.println("libro aggiunto con sucesso al catalogo");
    }

    public void cercaLibro(libro l){
        if (!listaLibri.contains(l)){
            System.out.println("libro non esiste nel catalogo");
            return;
        }
        System.out.println("il libro è presente nel catalogo");
    }
    public void aggiungiUtente(utente u){
         if (listaUtenti.contains(u)){
             System.out.println("Utnete gia presente in lista");
             return;
         }
          listaUtenti.add(u);
          System.out.println("libro aggiunto con sucesso alla lista");
    }
    public void cercaUtente(utente u){
         if (!listaUtenti.contains(u)){
            System.out.println("Utnete non presente in lista");
            return;
        }
        System.out.println("utente è presente nella lista");
    }

    public void StampaUtenti(){
        System.out.println("Lista Utenti");
        Iterator<utente> it=listaUtenti.iterator();
        while (it.hasNext()) { 
            utente u=it.next();
            u.InfoUtente();
        }

    }

    public void StampaLibri(){
        System.out.println("Lista Libri");
        Iterator<libro> it=listaLibri.iterator();
         while (it.hasNext()) { 
            libro l=it.next();
            l.InfoLibro();

        }

    }
}
