package koskita.fitur1_akun;

import java.util.ArrayList;
import koskita.core.FileUtil;

/**
 * Layanan autentikasi dan manajemen daftar akun pengguna KosKita.
 * Menangani registrasi penyewa, login, logout, pencarian user, dan persistensi lokal.
 *
 * @author Rafif Naufal Pratama (103032400144)
 */
public class AuthService {

    private static final String FILE_NAME = "users.dat";

    private ArrayList<User> daftarUser;
    private User userAktif;

    public AuthService() {
        this.daftarUser = new ArrayList<>();
        muatData();
    }

    public boolean register(User userBaru) {
        if (userBaru == null || userBaru.getUsername() == null || userBaru.getUsername().isBlank()) {
            return false;
        }
        if (cariUser(userBaru.getUsername()) != null) {
            return false;
        }
        daftarUser.add(userBaru);
        simpanData();
        return true;
    }

    public Penyewa registerPenyewa(String nama, String username, String password,
                                   String noHp, String email, String noKtp, String pekerjaan) {
        if (cariUser(username) != null) {
            return null;
        }
        String id = "USR-" + String.format("%03d", daftarUser.size() + 1);
        Penyewa penyewa = new Penyewa(id, nama.trim(), username.trim().toLowerCase(),
                password, noHp.trim(), email.trim(), noKtp.trim(), pekerjaan.trim());
        daftarUser.add(penyewa);
        simpanData();
        return penyewa;
    }

    public User login(String username, String password) {
        User u = cariUser(username);
        if (u != null && u.cekPassword(password)) {
            this.userAktif = u;
            return u;
        }
        return null;
    }

    public User login(String username, String password, String expectedRole) {
        User u = cariUser(username);
        if (u != null && u.cekPassword(password)
                && (expectedRole == null || u.getRole().equalsIgnoreCase(expectedRole))) {
            this.userAktif = u;
            return u;
        }
        return null;
    }

    public void logout() {
        this.userAktif = null;
    }

    public User cariUser(String username) {
        if (username == null) {
            return null;
        }
        for (User u : daftarUser) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                return u;
            }
        }
        return null;
    }

    public User cariUserById(String idUser) {
        if (idUser == null) {
            return null;
        }
        for (User u : daftarUser) {
            if (u.getIdUser().equals(idUser)) {
                return u;
            }
        }
        return null;
    }

    public ArrayList<Penyewa> getSemuaPenyewa() {
        ArrayList<Penyewa> hasil = new ArrayList<>();
        for (User u : daftarUser) {
            if (u instanceof Penyewa) {
                hasil.add((Penyewa) u);
            }
        }
        return hasil;
    }

    public Pemilik getPemilik() {
        for (User u : daftarUser) {
            if (u instanceof Pemilik) {
                return (Pemilik) u;
            }
        }
        return null;
    }

    public ArrayList<User> getDaftarUser() {
        return daftarUser;
    }

    public User getUserAktif() {
        return userAktif;
    }

    public void simpanData() {
        FileUtil.simpan(FILE_NAME, daftarUser);
    }

    public void muatData() {
        this.daftarUser = FileUtil.muat(FILE_NAME);
    }
}
