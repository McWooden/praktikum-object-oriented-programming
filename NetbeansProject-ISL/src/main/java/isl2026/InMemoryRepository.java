package isl2026;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Implementasi repositori generik in-memory menggunakan LinkedHashMap agar urutan penyisipan terjaga.
 *
 * @param <T> Tipe entitas domain
 * @param <ID> Tipe pengenal unik entitas
 */
public class InMemoryRepository<T, ID> implements Repository<T, ID> {
    private final Map<ID, T> penyimpanan = new LinkedHashMap<>();
    private final Function<T, ID> ekstraktorId;
    private final String namaEntitas;

    public InMemoryRepository(Function<T, ID> ekstraktorId) {
        this("Data", ekstraktorId);
    }

    public InMemoryRepository(String namaEntitas, Function<T, ID> ekstraktorId) {
        if (ekstraktorId == null) {
            throw new IllegalArgumentException("Ekstraktor ID wajib diisi!");
        }
        this.namaEntitas = (namaEntitas == null || namaEntitas.isBlank()) ? "Data" : namaEntitas;
        this.ekstraktorId = ekstraktorId;
    }

    @Override
    public void simpan(T entitas) {
        if (entitas == null) {
            throw new IllegalArgumentException("Entitas tidak boleh null!");
        }
        ID id = ekstraktorId.apply(entitas);
        if (id == null) {
            throw new IllegalArgumentException("ID entitas tidak boleh null!");
        }
        penyimpanan.put(id, entitas);
    }

    @Override
    public Optional<T> cari(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(penyimpanan.get(id));
    }

    @Override
    public T ambil(ID id) throws DataTidakDitemukanException {
        return cari(id).orElseThrow(() ->
                new DataTidakDitemukanException(namaEntitas, String.valueOf(id)));
    }

    @Override
    public List<T> semua() {
        return new ArrayList<>(penyimpanan.values());
    }
}
