package isl2026;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak generik repositori penyimpanan entitas berbasis tipe T dan kunci ID.
 *
 * @param <T> Tipe entitas domain
 * @param <ID> Tipe pengenal unik entitas
 */
public interface Repository<T, ID> {
    void simpan(T entitas);
    Optional<T> cari(ID id);
    T ambil(ID id) throws DataTidakDitemukanException;
    List<T> semua();
}
