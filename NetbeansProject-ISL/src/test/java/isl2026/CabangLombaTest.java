package isl2026;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CabangLombaTest {

    @Test
    void kurangiKuotaBatasValid_BerhasilKurangiDanCapaiNol() throws KuotaPenuhException {
        CabangLomba ctf = new CabangLomba("L06", "Capture The Flag (CTF)", 20000, 1);
        ctf.kurangiKuota();
        assertEquals(0, ctf.getKuota(), "Kuota batas 1 harus berkurang menjadi 0");
    }

    @Test
    void kurangiKuotaSaatPenuh_MelemparKuotaPenuhException() {
        CabangLomba futsal = new CabangLomba("L01", "Futsal", 80000, 0);
        KuotaPenuhException ex = assertThrows(KuotaPenuhException.class, futsal::kurangiKuota);

        assertAll("Detail KuotaPenuhException",
                () -> assertEquals("L01", ex.getIdLomba()),
                () -> assertEquals("Futsal", ex.getNamaLomba()),
                () -> assertEquals(0, ex.getSisaKuota())
        );
    }

    @ParameterizedTest
    @CsvSource({
            "L01, Futsal, 80000, -1",
            "L02, Badminton, -40000, 10",
            "'', Mobile Legends, 50000, 10"
    })
    void konstruktorCabangLombaInvalid_MelemparIllegalArgumentException(
            String id, String nama, int biaya, int kuota) {
        assertThrows(IllegalArgumentException.class,
                () -> new CabangLomba(id, nama, biaya, kuota));
    }

    @Test
    void equalsDanHashCode_MenggabungkanObjekBerIdSamaDiSet() {
        CabangLomba a = new CabangLomba("L01", "Futsal", 80000, 12);
        CabangLomba b = new CabangLomba("l01", "Futsal Putra", 80000, 10);

        Set<CabangLomba> set = new LinkedHashSet<>();
        set.add(a);
        set.add(b);

        assertAll("Kontrak equals & hashCode CabangLomba",
                () -> assertEquals(a, b),
                () -> assertEquals(a.hashCode(), b.hashCode()),
                () -> assertEquals(1, set.size())
        );
    }
}
