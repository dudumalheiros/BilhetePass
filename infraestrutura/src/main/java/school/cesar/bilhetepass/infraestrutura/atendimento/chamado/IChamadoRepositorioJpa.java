package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import school.cesar.bilhetepass.aplicacao.atendimento.chamado.ChamadoProjecao;
import school.cesar.bilhetepass.dominio.atendimento.chamado.SituacaoChamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;

public interface IChamadoRepositorioJpa extends JpaRepository<ChamadoJpa, String> {
	@Query("""
			select count(c) > 0
			  from ChamadoJpa c
			 where c.pedido = :pedido
			   and c.tipo = school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado.REEMBOLSO
			   and c.decisao is null
			""")
	boolean existeReembolsoEmAnalise(String pedido);

	@Query("""
			select count(c) > 0
			  from ChamadoJpa c
			 where c.comprador = :comprador
			   and c.tipo = school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado.CATEGORIA_ESPECIAL
			   and c.situacao = school.cesar.bilhetepass.dominio.atendimento.chamado.SituacaoChamado.ENCERRADO
			   and lower(c.resolucao) like lower(concat('%', :categoria, '%'))
			""")
	boolean existeAutorizacaoDeCategoriaEspecial(String comprador, String categoria);

	@Query("""
			select new school.cesar.bilhetepass.aplicacao.atendimento.chamado.ChamadoProjecao(c.identificador, c.pedido, c.comprador, c.tipo, c.situacao, c.abertoEm)
			  from ChamadoJpa c
			 where (:comprador is null or lower(c.comprador) like :comprador escape '\\')
			   and (:tipo is null or c.tipo = :tipo)
			   and (:situacao is null or c.situacao = :situacao)
			""")
	Page<ChamadoProjecao> pesquisar(@Nullable String comprador, @Nullable TipoChamado tipo,
			@Nullable SituacaoChamado situacao, Pageable pageable);
}
