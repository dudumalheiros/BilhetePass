package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IPedidoRepositorioJpa extends JpaRepository<PedidoJpa, Long> {
	@Query("""
			select coalesce(sum(1), 0)
			  from PedidoJpa p
			  join p.ingressos i
			 where i.lote = :lote
			   and i.invalido = false
			   and p.situacao <> school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido.EXPIRADO
			""")
	int contarUnidadesComprometidas(String lote);

	@Query("""
			select p
			  from PedidoJpa p
			 where p.evento = :evento
			""")
	java.util.List<PedidoJpa> buscarPorEvento(String evento);
}
