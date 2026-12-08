package school.cesar.bilhetepass.infraestrutura.comunicacao.comunicado;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.ComunicadoProjecao;

public interface IComunicadoRepositorioJpa extends JpaRepository<ComunicadoJpa, Long> {
	@Query(value = """
			select new school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.ComunicadoProjecao(
				c.id, c.evento, c.lote, c.audiencia, c.autor, c.assunto, c.texto, size(c.destinatarios),
				case when size(c.opcoes) > 0 then true else false end, c.enviadoEm)
			from ComunicadoJpa c where c.autor = :usuario or :usuario member of c.destinatarios
			""", countQuery = """
			select count(c) from ComunicadoJpa c where c.autor = :usuario or :usuario member of c.destinatarios
			""")
	Page<ComunicadoProjecao> pesquisar(String usuario, Pageable pagina);
}
