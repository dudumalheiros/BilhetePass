package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido;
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
			select count(i)
			  from PedidoJpa p
			  join p.ingressos i
			 where p.comprador = :comprador
			   and p.evento = :evento
			   and i.categoria = :categoria
			   and i.invalido = false
			   and i.situacao in (school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso.VALIDO,
			                      school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso.UTILIZADO)
			   and p.situacao <> school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido.EXPIRADO
			""")
	int contarIngressosDaCategoria(String comprador, String evento, String categoria);

	@Query("select count(i) > 0 from PedidoJpa p join p.ingressos i join i.checkins c where p.evento=:evento and lower(i.titularContato)=lower(:email) and c.revertidoEm is null")
	boolean compareceu(String evento, String email);

	@Query("select count(i) > 0 from PedidoJpa p join p.ingressos i where i.lote=:lote")
	boolean temHistorico(String lote);

	@Query("select count(i) from PedidoJpa p join p.ingressos i where p.evento=:evento and i.invalido=false and p.situacao <> school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido.EXPIRADO")
	int comprometidasNoEvento(String evento);

	@Query(value = """
			select new school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoProjecao(
			       cast(p.identificador as string), p.comprador, p.evento, e.nome, p.situacao, p.formaPagamento,
			       p.criadoEm, count(i), coalesce(sum(i.preco), 0) - p.desconto)
			  from PedidoJpa p
			  join school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoJpa e on e.identificador = p.evento
			  left join p.ingressos i
			 where (:comprador is null or p.comprador = :comprador)
			   and (:evento is null or p.evento = :evento)
			   and (:situacao is null or p.situacao = :situacao)
			 group by p.identificador, p.comprador, p.evento, e.nome, p.situacao, p.formaPagamento, p.criadoEm,
			          p.desconto
			""", countQuery = """
			select count(p)
			  from PedidoJpa p
			 where (:comprador is null or p.comprador = :comprador)
			   and (:evento is null or p.evento = :evento)
			   and (:situacao is null or p.situacao = :situacao)
			""")
	org.springframework.data.domain.Page<school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoProjecao> pesquisar(
			@org.jspecify.annotations.Nullable String comprador, @org.jspecify.annotations.Nullable String evento,
			@org.jspecify.annotations.Nullable SituacaoPedido situacao,
			org.springframework.data.domain.Pageable pageable);

	@Query("""
			select new school.cesar.bilhetepass.aplicacao.vendas.pedido.IngressoProjecao(
			       cast(p.identificador as string), index(i) + 1, p.comprador, p.evento, e.nome, e.inicio, coalesce(i.lote, 'CORTESIA'),
			       coalesce(l.nome, 'Cortesia'), i.categoria, i.titularNome, i.titularContato, i.situacao, i.codigoValidacao)
			  from PedidoJpa p
			  join p.ingressos i
			  join school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoJpa e on e.identificador = p.evento
			  left join school.cesar.bilhetepass.infraestrutura.eventos.evento.LoteJpa l on l.identificador = i.lote
			 where p.situacao = school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido.APROVADO
			   and (p.comprador = :usuario or (:email is not null and i.titularContato = :email))
			 order by p.criadoEm desc, p.identificador desc, index(i)
			""")
	java.util.List<school.cesar.bilhetepass.aplicacao.vendas.pedido.IngressoProjecao> listarIngressosDoUsuario(
			String usuario, @org.jspecify.annotations.Nullable String email);

	@Query("""
			select new school.cesar.bilhetepass.aplicacao.vendas.pedido.IngressoProjecao(
			       cast(p.identificador as string), index(i) + 1, p.comprador, p.evento, e.nome, e.inicio, coalesce(i.lote, 'CORTESIA'),
			       coalesce(l.nome, 'Cortesia'), i.categoria, i.titularNome, i.titularContato, i.situacao, i.codigoValidacao)
			  from PedidoJpa p
			  join p.ingressos i
			  join school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoJpa e on e.identificador = p.evento
			  left join school.cesar.bilhetepass.infraestrutura.eventos.evento.LoteJpa l on l.identificador = i.lote
			 where p.situacao = school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido.APROVADO
			   and p.evento = :evento
			 order by i.titularNome, p.identificador, index(i)
			""")
	java.util.List<school.cesar.bilhetepass.aplicacao.vendas.pedido.IngressoProjecao> listarIngressosDoEvento(
			String evento);

	@Query("""
			select distinct p
			  from PedidoJpa p
			  join p.ingressos i
			 where i.codigoValidacao = :codigo
			    or :codigo member of i.codigosSubstituidos
			""")
	java.util.Optional<PedidoJpa> buscarPorCodigoValidacao(String codigo);

	@Query("""
			select p.identificador
			  from PedidoJpa p
			 where p.criadoEm <= :criadoAte
			   and p.situacao in (school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido.AGUARDANDO_PAGAMENTO,
			                      school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido.AGUARDANDO_APROVACAO)
			 order by p.criadoEm asc
			""")
	java.util.List<Long> listarIdentificadoresDeReservasCriadasAte(java.time.Instant criadoAte);

	@Query("""
			select p
			  from PedidoJpa p
			 where p.evento = :evento
			""")
	java.util.List<PedidoJpa> buscarPorEvento(String evento);
}
