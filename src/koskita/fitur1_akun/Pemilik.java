package koskita.fitur1_akun;

/**
 * Representasi akun Pemilik Kos pada aplikasi KosKita.
 *
 * @author Rafif Naufal Pratama (103032400144)
 */
public class Pemilik extends User {

    private static final long serialVersionUID = 1L;

    private String namaKos;
    private String alamatKos;

    public Pemilik(String idUser, String nama, String username, String password,
                   String noHp, String email, String namaKos, String alamatKos) {
        super(idUser, nama, username, password, noHp, email);
        this.namaKos = namaKos;
        this.alamatKos = alamatKos;
    }

    @Override
    public String getRole() {
        return "PEMILIK";
    }

    public String getNamaKos() {
        return namaKos;
    }

    public void setNamaKos(String namaKos) {
        this.namaKos = namaKos;
    }

    public String getAlamatKos() {
        return alamatKos;
    }

    public void setAlamatKos(String alamatKos) {
        this.alamatKos = alamatKos;
    }
}
