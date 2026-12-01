package school.cesar.bilhetepass.infra.persistencia;

import org.springframework.stereotype.Repository;
import school.cesar.bilhetepass.dominio.bilheteria.Lote;
import school.cesar.bilhetepass.dominio.bilheteria.LoteId;
import school.cesar.bilhetepass.dominio.bilheteria.LoteRepository;

import java.util.List;
import java.util.Optional;

@Repository
class LoteRepositoryJpa implements LoteRepository {
    private final LoteJpaDao dao;

    LoteRepositoryJpa(LoteJpaDao dao) { this.dao = dao; }

    @Override
    public Optional<Lote> porId(LoteId id) {
        return dao.findById(id.valor()).map(LoteMapper::paraDominio);
    }

    @Override
    public Optional<Lote> porNome(String nome) {
        return dao.findByNome(nome).map(LoteMapper::paraDominio);
    }

    @Override
    public List<Lote> todos() {
        return dao.findAll().stream().map(LoteMapper::paraDominio).toList();
    }

    @Override
    public void salvar(Lote lote) {
        LoteJpa existente = dao.findById(lote.id().valor()).orElse(null);
        dao.save(LoteMapper.paraJpa(lote, existente));
    }
}
