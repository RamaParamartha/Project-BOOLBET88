package boolbet88.model;

/**
 * Superclass abstrak yang merepresentasikan entitas pengguna dalam sistem BOOLBET88.
 */
public abstract class Person {

    protected int id;
    protected String nama;
    protected String username;
    protected String password;

    public Person() {
    }

    public Person(int id, String nama, String username, String password) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Method abstrak untuk mengembalikan peran atau status pengguna secara polimorfis.
     * @return String representasi role pengguna
     */
    public abstract String getRole();
}
