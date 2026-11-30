package isl2026;

/**
 * Kontrak repositori khusus entitas Pendaftaran yang mewarisi Repository generik.
 */
public interface PendaftaranRepository extends Repository<Pendaftaran, String> {
    boolean sudahTerdaftarRombelPadaLomba(String namaRombel, String idLomba);
}
