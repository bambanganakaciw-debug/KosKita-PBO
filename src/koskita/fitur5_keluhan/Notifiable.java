package koskita.fitur5_keluhan;

/**
 * Interface bagi entitas pengguna yang dapat menerima dan menyimpan notifikasi.
 *
 * @author Raffa Al Rasyid (103032400031)
 */
public interface Notifiable {

    /**
     * Menerima notifikasi baru dan menyimpannya ke kotak masuk pengguna.
     *
     * @param notif objek notifikasi yang diterima
     */
    void terimaNotifikasi(Notifikasi notif);

    /**
     * Menghitung jumlah notifikasi yang belum dibaca.
     *
     * @return jumlah notifikasi belum dibaca
     */
    int getNotifBelumDibaca();
}
