package isl2026;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PendaftaranTest {

    private PerwakilanRombel rombel;
    private CabangLomba futsal;
    private CabangLomba crimping;
    private CabangLomba badminton;

    @BeforeEach
    void setUp() {
        rombel = new PerwakilanRombel("P01", "Raka", "123", "TI-25-A", "Garuda TI", "08123456789");
        futsal = new CabangLomba("L01", "Futsal", 80000, 10);
        badminton = new CabangLomba("L02", "Badminton (Ganda Putra/Putri)", 40000, 10);
        crimping = new CabangLomba("L07", "Crimping Kabel", 10000, 10);
    }

    @Test
    void tambahLombaSamaDuaKali_TidakDuplikasiDanKuotaBerkurangSekali() throws KuotaPenuhException {
        Pendaftaran reg = new Pendaftaran("REG-001", rombel, false, "11-11-2026");

        boolean pertama = reg.tambahLomba(futsal);
        boolean kedua = reg.tambahLomba(futsal);

        assertAll("Deduplikasi lomba dalam satu pendaftaran",
                () -> assertTrue(pertama),
                () -> assertFalse(kedua),
                () -> assertEquals(1, reg.getDaftarLombaDipilih().size()),
                () -> assertEquals(9, futsal.getKuota())
        );
    }

    @Test
    void hitungTotalBiaya_SatuanMenjumlahkanTarifCabang() throws KuotaPenuhException {
        Pendaftaran reg = new Pendaftaran("REG-002", rombel, false, "11-11-2026");
        reg.tambahLomba(futsal);
        reg.tambahLomba(crimping);

        assertEquals(90000, reg.hitungTotalBiaya());
    }

    @Test
    void hitungTotalBiaya_PaketBundlingTetapDuaRatusLimaPuluhRibu() throws KuotaPenuhException {
        Pendaftaran reg = new Pendaftaran("REG-003", rombel, true, "11-11-2026");
        reg.tambahLomba(futsal);
        reg.tambahLomba(badminton);
        reg.tambahLomba(crimping);

        assertEquals(250000, reg.hitungTotalBiaya());
    }

    @Test
    void setPembayaranBuktiKosong_MelemparIllegalArgumentException() {
        Pendaftaran reg = new Pendaftaran("REG-004", rombel, false, "11-11-2026");
        assertThrows(IllegalArgumentException.class,
                () -> reg.setPembayaran("Transfer DANA", "   "));
    }
}
