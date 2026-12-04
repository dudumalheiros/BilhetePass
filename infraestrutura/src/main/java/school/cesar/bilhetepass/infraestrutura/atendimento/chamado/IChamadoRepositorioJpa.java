package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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
}
