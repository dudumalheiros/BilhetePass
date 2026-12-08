package school.cesar.bilhetepass.infraestrutura.eventos.patrocinador;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorProjecao;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.CotaPatrocinio;

public interface IPatrocinadorRepositorioJpa extends JpaRepository<PatrocinadorJpa, Long> {
	@Query("""
			select count(p) > 0
			  from PatrocinadorJpa p
			 where p.cnpj = :cnpj
			   and (:identificadorIgnorado is null or p.identificador <> :identificadorIgnorado)
			""")
	boolean existePorCnpj(String cnpj, @Nullable Long identificadorIgnorado);

	@Query("""
			select new school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorProjecao(p.identificador, p.nomeFantasia, p.razaoSocial, p.cnpj, p.cota, p.site, p.ativo)
			  from PatrocinadorJpa p
			 where (:nome is null or lower(p.nomeFantasia) like :nome escape '\\' or lower(p.razaoSocial) like :nome escape '\\')
			   and (:cota is null or p.cota = :cota)
			   and (:ativo is null or p.ativo = :ativo)
			""")
	Page<PatrocinadorProjecao> pesquisar(@Nullable String nome, @Nullable CotaPatrocinio cota,
			@Nullable Boolean ativo, Pageable pageable);
}
