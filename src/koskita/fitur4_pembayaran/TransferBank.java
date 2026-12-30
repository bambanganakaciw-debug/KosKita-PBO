package koskita.fitur4_pembayaran;

import java.time.LocalDateTime;

/**
 * Metode pembayaran melalui Transfer Bank dengan informasi bank, nomor rekening,
 * dan kode/bukti transfer.
 *
 * @author Gadi Rafa Shaquille (103032400145)
 */
public class TransferBank extends MetodePembayaran {

    private static final long serialVersionUID = 1L;

    private String namaBank;
    private String noRekening;
    private String buktiTransfer;

    public TransferBank(String idTransaksi, String namaBank, String noRekening, String buktiTransfer) {
        super(idTransaksi);
        this.namaBank = namaBank;
        this.noRekening = noRekening;
        this.buktiTransfer = buktiTransfer;
    }

    @Override
    public boolean proses(Tagihan tagihan) {
        if (tagihan == null || namaBank == null || namaBank.isBlank()
                || noRekening == null || noRekening.isBlank()) {
            return false;
        }
        this.jumlahBayar = tagihan.getTotal();
        this.waktuBayar = LocalDateTime.now();
        return true;
    }

    public String getNamaBank() {
        return namaBank;
    }

    public String getNoRekening() {
        return noRekening;
    }

    public String getBuktiTransfer() {
        return buktiTransfer;
    }

    @Override
    public String getNamaMetode() {
        return "Transfer Bank (" + namaBank + ")";
    }

    @Override
    public String getRingkasanDetail() {
        return "Bank " + namaBank + " | Rek: " + noRekening
                + " | Ref: " + (buktiTransfer == null || buktiTransfer.isBlank() ? "-" : buktiTransfer);
    }
}
