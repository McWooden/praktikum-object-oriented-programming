package isl2026;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PendaftaranServiceIntegrationTest {

    private PendaftaranRepository repository;
    private PendaftaranService service;
    private CabangLomba futsal;
    private CabangLomba badminton;
    private PerwakilanRombel timA;
    private PerwakilanRombel timB;

    @BeforeEach
    void setUp() {
        repository = new MemoryPendaftaranRepository();
        service = new PendaftaranService(repository);
        futsal = new CabangLomba("L01", "Futsal", 80000, 8);
        badminton = new CabangLomba("L02", "Badminton (Ganda Putra/Putri)", 40000, 12);
        timA = new PerwakilanRombel("P01", "Raka", "123", "ti-25-a", "Garuda TI", "08123456789");
        timB = new PerwakilanRombel("P02", "Sani", "123", "TI-25-B", "Elang TI", "08129876543");
    }

    @Test
    void daftarkanPesertaSukses_StatusPendingKuotaBerkurangDanTersimpan() throws IslException {
        Pendaftaran reg1 = new Pendaftaran("REG-001", timA, false, "11-11-2026");
        reg1.tambahLomba(futsal);

        boolean sukses = service.daftarkanPeserta(reg1, new BayarDana(), "TRX-DANA-001");
        Pendaftaran tersimpan = repository.ambil("reg-001");

        assertAll("Verifikasi registrasi sukses",
                () -> assertTrue(sukses),
                () -> assertEquals("PENDING", reg1.getStatusBayar()),
                () -> assertEquals(7, futsal.getKuota()),
                () -> assertEquals("TI-25-A", tersimpan.getPeserta().getNamaRombel())
        );
    }

    @Test
    void daftarkanPesertaDuplikasiRombel_MelemparExceptionDanRollbackKuota() throws IslException {
        Pendaftaran reg1 = new Pendaftaran("REG-001", timA, false, "11-11-2026");
        reg1.tambahLomba(futsal);
        service.daftarkanPeserta(reg1, new BayarDana(), "TRX-DANA-001");

        Pendaftaran regGanda = new Pendaftaran("REG-002", timA, false, "11-11-2026");
        regGanda.tambahLomba(futsal);
        assertEquals(6, futsal.getKuota(), "Kuota sempat berkurang sebelum transaksi dikirim ke service");

        DuplikasiRombelException ex = assertThrows(DuplikasiRombelException.class,
                () -> service.daftarkanPeserta(regGanda, new BayarTunai(), "KWT-002"));

        assertAll("Rollback kuota saat duplikasi rombel",
                () -> assertEquals("TI-25-A", ex.getNamaRombel()),
                () -> assertEquals("Futsal", ex.getNamaLomba()),
                () -> assertEquals(7, futsal.getKuota(), "Kuota harus pulih kembali ke 7 setelah rollback"),
                () -> assertEquals(1, service.getSemuaPendaftaran().size())
        );
    }

    @Test
    void daftarkanPesertaBuktiKosong_GagalDanRollbackKuota() throws IslException {
        Pendaftaran reg = new Pendaftaran("REG-003", timA, false, "11-11-2026");
        reg.tambahLomba(badminton);

        assertThrows(IllegalArgumentException.class,
                () -> service.daftarkanPeserta(reg, new BayarDana(), " "));

        assertEquals(12, badminton.getKuota(), "Kuota badminton harus pulih ke 12 setelah rollback");
    }

    @Test
    void verifikasiPembayaranLunasDanHitungKas_MengakumulasiTransaksiLunas() throws IslException {
        Pendaftaran reg1 = new Pendaftaran("REG-001", timA, false, "11-11-2026");
        reg1.tambahLomba(futsal);
        service.daftarkanPeserta(reg1, new BayarDana(), "TRX-DANA-001");

        Pendaftaran reg2 = new Pendaftaran("REG-002", timB, false, "11-11-2026");
        reg2.tambahLomba(badminton);
        service.daftarkanPeserta(reg2, new BayarTunai(), "KWT-002");

        service.verifikasiPembayaran("REG-001", true);
        service.verifikasiPembayaran("REG-002", false);

        assertAll("Verifikasi kas lunas dan status ditolak",
                () -> assertEquals("LUNAS", reg1.getStatusBayar()),
                () -> assertEquals("DITOLAK", reg2.getStatusBayar()),
                () -> assertEquals(80000, service.hitungTotalKasLunas()),
                () -> assertEquals(12, badminton.getKuota(), "Kuota transaksi DITOLAK dipulihkan")
        );
    }

    @Test
    void verifikasiPembayaranIdFiktif_MelemparDataTidakDitemukanException() {
        DataTidakDitemukanException ex = assertThrows(DataTidakDitemukanException.class,
                () -> service.verifikasiPembayaran("REG-999", true));

        assertAll("Detail DataTidakDitemukanException",
                () -> assertEquals("Pendaftaran", ex.getJenisData()),
                () -> assertEquals("REG-999", ex.getIdDicari())
        );
    }

    @Test
    void rekapJumlahTimPerLomba_MengelompokkanDanMengurutkanTreeMap() throws IslException {
        Pendaftaran reg1 = new Pendaftaran("REG-001", timA, false, "11-11-2026");
        reg1.tambahLomba(futsal);
        reg1.tambahLomba(badminton);
        service.daftarkanPeserta(reg1, new BayarDana(), "TRX-001");

        Pendaftaran reg2 = new Pendaftaran("REG-002", timB, false, "11-11-2026");
        reg2.tambahLomba(futsal);
        service.daftarkanPeserta(reg2, new BayarTunai(), "KWT-002");

        Map<String, Long> rekap = service.rekapJumlahTimPerLomba();

        assertAll("Rekapitulasi TreeMap terurut alfabetis",
                () -> assertInstanceOf(TreeMap.class, rekap),
                () -> assertEquals(1L, rekap.get("Badminton (Ganda Putra/Putri)")),
                () -> assertEquals(2L, rekap.get("Futsal"))
        );
    }
}
