package school.cesar.bilhetepass.bdd;

import school.cesar.bilhetepass.dominio.bilheteria.Lote;
import school.cesar.bilhetepass.dominio.bilheteria.LoteId;
import school.cesar.bilhetepass.dominio.bilheteria.LoteRepository;

import java.util.*;

class RepositorioEmMemoria implements LoteRepository {
    private final Map<UUID, Lote> porId = new LinkedHashMap<>();

    @Override public Optional<Lote> porId(LoteId id) { return Optional.ofNullable(porId.get(id.valor())); }

    @Override public Optional<Lote> porNome(String nome) {
        return porId.values().stream().filter(l -> l.nome().equals(nome)).findFirst();
    }

    @Override public List<Lote> todos() { return new ArrayList<>(porId.values()); }

    @Override public void salvar(Lote lote) { porId.put(lote.id().valor(), lote); }
}
