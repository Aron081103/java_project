public class clientMain {
    public static void main(String[] args) {
        biblioteca b= new biblioteca();
        utente u= new utente("Marco",1);
        libro l= new libro("One Piece","Echiro Oda");
        b.aggiungiLibro(l);
        b.aggiungiUtente(u);

        b.StampaLibri();
        b.StampaUtenti();
    }
}
