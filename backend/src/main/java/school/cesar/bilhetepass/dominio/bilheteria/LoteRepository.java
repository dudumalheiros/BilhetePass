package school.cesar.bilhetepass.dominio.bilheteria;

import java.util.List;
import java.util.Optional;

public interface LoteRepository {
    Optional<Lote> porId(LoteId id);
    Optional<Lote> porNome(String nome);
    List<Lote> todos();
    void salvar(Lote lote);
}
