package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DIBATALKAN;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DIPINJAM;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DISETUJUI;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DITOLAK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tes keputusan A-07: status terhadap jadwal dan kuota. */
class StatusKuotaTest {

    private int kuota;
    private JadwalPeminjaman jadwal;
    private Peminjam budi;
    private Ruang ruang;

    @BeforeEach
    void siapkan() {
        kuota = Varian.aktif().kuotaLaptop;
        jadwal = new JadwalPeminjaman(kuota);
        budi = peminjam("P-BUDI");
        ruang = ruang("R-1");
    }

    /** Isi jadwal dengan laptop milik budi sebanyak kuota, lalu terapkan langkah status yang diberikan. */
    private void isiLaptopBudi(Consumer<Peminjaman> ubah) {
        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = pinjam("k" + i, budi, laptop("L-" + i), 8, 9);
            ubah.accept(p);
            jadwal.tambah(p);
        }
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        Peminjaman lama = pinjam("1", peminjam("P1"), ruang, 9, 11);
        lama.ubahStatus(DITOLAK);
        jadwal.tambah(lama);

        assertThat(jadwal.bentrok(pinjam("2", peminjam("P2"), ruang, 10, 12))).isFalse();
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        Peminjaman lama = pinjam("1", peminjam("P1"), ruang, 9, 11);
        lama.ubahStatus(DISETUJUI);
        lama.ubahStatus(DIBATALKAN);
        jadwal.tambah(lama);

        assertThat(jadwal.bentrok(pinjam("2", peminjam("P2"), ruang, 10, 12))).isFalse();
    }

    @Test
    void diajukanMenempatiJadwal() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang, 9, 11));

        assertThat(jadwal.bentrok(pinjam("2", peminjam("P2"), ruang, 10, 12))).isTrue();
    }

    @Test
    void diajukanTidakDihitungDalamKuota() {
        isiLaptopBudi(p -> { });

        assertThatCode(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 8, 9)))
                .doesNotThrowAnyException();
    }

    @Test
    void disetujuiDihitungDalamKuota() {
        isiLaptopBudi(p -> p.ubahStatus(DISETUJUI));

        assertThatThrownBy(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 8, 9)))
                .isInstanceOf(KuotaHabisException.class);
    }

    @Test
    void dipinjamDihitungDalamKuota() {
        isiLaptopBudi(p -> {
            p.ubahStatus(DISETUJUI);
            p.ubahStatus(DIPINJAM);
        });

        assertThatThrownBy(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 8, 9)))
                .isInstanceOf(KuotaHabisException.class);
    }

    @Test
    void ditolakTidakDihitungDalamKuota() {
        isiLaptopBudi(p -> p.ubahStatus(DITOLAK));

        assertThatCode(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 8, 9)))
                .doesNotThrowAnyException();
    }
}