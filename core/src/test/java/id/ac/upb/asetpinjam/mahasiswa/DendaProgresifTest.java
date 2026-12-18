package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.model.Ruang;
import org.junit.jupiter.api.Test;

/** Tes keputusan AL-02: persentase tambahan bertingkat 0%, 15%, 30%, 60%. */
class DendaProgresifTest {

    private final Ruang ruang = new Ruang("R-01", "Aula", 10);
    private final DendaProgresif progresif = new DendaProgresif();

    @Test
    void nolHariBerartiNol() {
        assertThat(progresif.hitung(ruang, 0)).isZero();
    }

    @Test
    void hari1Sampai2SamaDenganFlat() {
        assertThat(progresif.hitung(ruang, 2)).isEqualTo(ruang.hitungDenda(2));
    }

    @Test
    void hari3Sampai5TambahLimaBelasPersen() {
        long flat = ruang.hitungDenda(4);

        assertThat(progresif.hitung(ruang, 4)).isEqualTo(flat + flat * 15 / 100);
    }

    @Test
    void hari6Sampai10TambahTigaPuluhPersen() {
        long flat = ruang.hitungDenda(8);

        assertThat(progresif.hitung(ruang, 8)).isEqualTo(flat + flat * 30 / 100);
    }

    @Test
    void hari11KeAtasTambahEnamPuluhPersen() {
        long flat = ruang.hitungDenda(30);

        assertThat(progresif.hitung(ruang, 30)).isEqualTo(flat + flat * 60 / 100);
    }
}