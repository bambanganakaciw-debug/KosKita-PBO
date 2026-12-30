package koskita.fitur1_akun;

import java.io.Serializable;
import java.util.ArrayList;
import koskita.fitur5_keluhan.Notifiable;
import koskita.fitur5_keluhan.Notifikasi;

/**
 * Kelas abstrak induk untuk seluruh akun pengguna KosKita (Pemilik dan Penyewa).
 * Mengimplementasikan Notifiable untuk kotak masuk notifikasi dan Serializable
 * untuk penyimpanan lokal.
 *
 * @author Rafif Naufal Pratama (103032400144)
 */
public abstract class User implements Notifiable, Serializable {

    private static final long serialVersionUID = 1L;

    protected String idUser;
    protected String nama;
    protected String username;
    private String password;
    protected String noHp;
    protected String email;
    protected ArrayList<Notifikasi> daftarNotifikasi;

    public User(String idUser, String nama, String username, String password, String noHp, String email) {
        this.idUser = idUser;
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.noHp = noHp;
        this.email = email;
        this.daftarNotifikasi = new ArrayList<>();
    }

    public abstract String getRole();

    public boolean cekPassword(String inputPassword) {
        return this.password != null && this.password.equals(inputPassword);
    }

    public boolean gantiPassword(String passwordLama, String passwordBaru) {
        if (!cekPassword(passwordLama)) {
            return false;
        }
        if (passwordBaru == null || passwordBaru.trim().length() < 3) {
            return false;
        }
        this.password = passwordBaru.trim();
        return true;
    }

    @Override
    public void terimaNotifikasi(Notifikasi notif) {
        if (daftarNotifikasi == null) {
            daftarNotifikasi = new ArrayList<>();
        }
        if (notif != null) {
            daftarNotifikasi.add(0, notif);
        }
    }

    @Override
    public int getNotifBelumDibaca() {
        if (daftarNotifikasi == null) {
            return 0;
        }
        int count = 0;
        for (Notifikasi n : daftarNotifikasi) {
            if (!n.isDibaca()) {
                count++;
            }
        }
        return count;
    }

    public void tandaiSemuaNotifDibaca() {
        if (daftarNotifikasi == null) {
            return;
        }
        for (Notifikasi n : daftarNotifikasi) {
            n.tandaiDibaca();
        }
    }

    public ArrayList<Notifikasi> getDaftarNotifikasi() {
        if (daftarNotifikasi == null) {
            daftarNotifikasi = new ArrayList<>();
        }
        return daftarNotifikasi;
    }

    public String getIdUser() {
        return idUser;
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

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return nama + " (@" + username + ")";
    }
}
