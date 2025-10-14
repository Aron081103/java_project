/*
 *  Classe libro
 */
class libro{

    String name;
    String author;

    /*
     * constructor for libro
     */
    libro (String name, String author){
        this.name=name;
        this.author=author;
    }
    public void InfoLibro(){
        System.out.println("Titolo: " + name +", Autore"+ author );
    }

}