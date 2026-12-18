package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Test;

/** Tes keputusan AL-01: teks dirapikan dengan trim() saat disimpan. */
class NormalisasiTest {

    @Test
    void kodeDanNamaDiTrim() {
        Ruang r = new Ruang(" R-01 ", " Aula ", 10);

        assertThat(r.getKode()).isEqualTo("R-01");
        assertThat(r.getNama()).isEqualTo("Aula");
    }

    @Test
    void setNamaDiTrim() {
        Ruang r = new Ruang("R-01", "Aula", 10);
        r.setNama(" Lab ");

        assertThat(r.getNama()).isEqualTo("Lab");
    }

    @Test
    void teksLaptopDiTrim() {
        Laptop l = new Laptop("L-01", "Laptop", " i5/16GB ", " INV-9 ");

        assertThat(l.getSpesifikasi()).isEqualTo("i5/16GB");
        assertThat(l.getNomorInventaris()).isEqualTo("INV-9");
    }

    @Test
    void laboratoriumAlatLabDiTrim() {
        AlatLab a = new AlatLab("T-01", "Osiloskop", " Lab Elektronika ", TingkatRisiko.SEDANG);

        assertThat(a.getLaboratorium()).isEqualTo("Lab Elektronika");
    }
}