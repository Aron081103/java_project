public class utente {
    String name;
    int id;

    utente(String name, int id){
        this.name=name;
        this.id=id;
    }

    public void InfoUtente(){
        System.out.println("Nome: "+ name+", id: "+ id);
    }
}
