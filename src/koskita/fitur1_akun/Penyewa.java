package koskita.fitur1_akun;

/**
 * Representasi akun Penyewa Kos pada aplikasi KosKita.
 *
 * @author Rafif Naufal Pratama (103032400144)
 */
public class Penyewa extends User {

    private static final long serialVersionUID = 1L;

    private String noKtp;
    private String pekerjaan;

    public Penyewa(String idUser, String nama, String username, String password,
                   String noHp, String email, String noKtp, String pekerjaan) {
        super(idUser, nama, username, password, noHp, email);
        this.noKtp = noKtp;
        this.pekerjaan = pekerjaan;
    }

    @Override
    public String getRole() {
        return "PENYEWA";
    }

    public String getNoKtp() {
        return noKtp;
    }

    public void setNoKtp(String noKtp) {
        this.noKtp = noKtp;
    }

    public String getPekerjaan() {
        return pekerjaan;
    }

    public void setPekerjaan(String pekerjaan) {
        this.pekerjaan = pekerjaan;
    }
}
