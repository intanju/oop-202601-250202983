package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * True jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk aset yang sama.
     *
     * <p>Rentang diperlakukan setengah terbuka: [mulai, selesai). Jadi peminjaman yang selesai tepat
     * saat peminjaman lain mulai tidak dianggap bentrok (lihat docs/asumsi.md A-01).
     */
    public boolean bentrok(Peminjaman baru) {
        for (Peminjaman lama : daftar) {
            boolean asetSama = lama.getAset().getKode().equals(baru.getAset().getKode());
            boolean tumpangTindih = baru.getMulai().isBefore(lama.getSelesai())
                    && lama.getMulai().isBefore(baru.getSelesai());
            if (asetSama && menempatiJadwal(lama) && tumpangTindih) {
                return true;
            }
        }
        return false;
    }

    private boolean menempatiJadwal(Peminjaman p) {
        return p.getStatus() != StatusPeminjaman.DITOLAK && p.getStatus() != StatusPeminjaman.DIBATALKAN;
    }

    /** Semua peminjaman, diurutkan menaik menurut waktu mulai. */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> hasil = new ArrayList<>(daftar);
        hasil.sort(Comparator.comparing(Peminjaman::getMulai));
        return hasil;
    }

    /** Peminjaman dikelompokkan menurut kode aset, dengan urutan kunci sesuai urutan masuk. */
    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> hasil = new LinkedHashMap<>();
        for (Peminjaman p : daftar) {
            hasil.computeIfAbsent(p.getAset().getKode(), kode -> new ArrayList<>()).add(p);
        }
        return hasil;
    }

    /** Hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * TODO minggu 9: periksa lalu tambahkan.
     * Bentrok: PeminjamanBentrokException. Peminjam sudah memegang {@link #kuotaLaptop()} laptop yang
     * aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi: KuotaHabisException.
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset().getJenis() == JenisAset.LAPTOP
                && laptopAktif(baru.getPeminjam()) >= kuotaLaptop) {
            throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
        }
        daftar.add(baru);
    }

    private int laptopAktif(Peminjam peminjam) {
        int jumlah = 0;
        for (Peminjaman p : daftar) {
            boolean milikPeminjam = p.getPeminjam().id().equals(peminjam.id());
            boolean laptop = p.getAset().getJenis() == JenisAset.LAPTOP;
            boolean aktif = p.getStatus() == StatusPeminjaman.DISETUJUI
                    || p.getStatus() == StatusPeminjaman.DIPINJAM;
            if (milikPeminjam && laptop && aktif) {
                jumlah++;
            }
        }
        return jumlah;
    }
}