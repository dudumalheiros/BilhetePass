package school.cesar.bilhetepass.infraestrutura.comunidade.denuncia;

import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface IDenunciaRepositorioJpa extends JpaRepository<DenunciaJpa, Long> {
	@Override
	@EntityGraph(attributePaths = {"publicacao"})
	Optional<DenunciaJpa> findById(Long id);

	@Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
	@Query("select d from DenunciaJpa d where d.id=:id")
	Optional<DenunciaJpa> bloquear(Long id);

	@Query(value = """
			select new school.cesar.bilhetepass.aplicacao.comunidade.denuncia.DenunciaProjecao(
				p.id, p.publicacao.evento.identificador, p.publicacao.id, p.publicacao.texto, p.autor, p.motivo, p.recebida, p.decisao)
			from DenunciaJpa p where (:evento is null or p.publicacao.evento.identificador = :evento) and exists (select 1 from EquipeJpa e where e.usuario = :usuario and e.evento = p.publicacao.evento.identificador)
			""", countQuery = """
			select count(p) from DenunciaJpa p where (:evento is null or p.publicacao.evento.identificador = :evento) and exists (select 1 from EquipeJpa e where e.usuario = :usuario and e.evento = p.publicacao.evento.identificador)
			""")
	org.springframework.data.domain.Page<school.cesar.bilhetepass.aplicacao.comunidade.denuncia.DenunciaProjecao> pesquisar(
			@org.jspecify.annotations.Nullable String evento, String usuario, org.springframework.data.domain.Pageable pagina);
}
