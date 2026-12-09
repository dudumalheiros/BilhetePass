package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.*;
import java.util.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.util.ReflectionTestUtils;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.eventos.evento.*;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.ILocalConsulta;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.*;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.*;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.*;
import school.cesar.bilhetepass.infraestrutura.atendimento.autorizacaodecategoriaespecial.*;
import school.cesar.bilhetepass.infraestrutura.comunidade.publicacao.*;
import school.cesar.bilhetepass.infraestrutura.comunidade.denuncia.*;
import school.cesar.bilhetepass.infraestrutura.vendas.pedido.*;
import school.cesar.bilhetepass.infraestrutura.vendas.filaespera.IFilaEsperaRepositorioJpa;

@DataJpaTest
class OfertaComunidadeRepositorioTest {
	@Autowired EntityManager banco;
	@Autowired IEventoRepositorioJpa eventosJpa;
	@Autowired IAutorizacaoDeCategoriaEspecialRepositorioJpa pedidosDeAutorizacao;
	@Autowired IPublicacaoRepositorioJpa publicacoesJpa;
	@Autowired IDenunciaRepositorioJpa denunciasJpa;
	@Autowired IPedidoRepositorioJpa pedidos;
	@Autowired IFilaEsperaRepositorioJpa fila;
	final EventoIdentificador id = new EventoIdentificador("E1");
	final Instant agora = Instant.parse("2027-01-01T12:00:00Z");
	EventoRepositorio eventos;

	@BeforeEach
	void preparar() {
		eventos = new EventoRepositorio(eventosJpa);
		var inicio = LocalDateTime.parse("2027-03-15T20:00");
		eventos.incluir(new Evento(id, "Festival", "Descrição", CategoriaEvento.SHOW, ClassificacaoEtaria.LIVRE,
				new LocalIdentificador("L1"), inicio, inicio.plusHours(2), Optional.empty(), Optional.empty(), Optional.empty()));
	}

	void recarregar() {
		banco.flush();
		banco.clear();
	}

	@Test
	void eventoAntigoRecebeAdministradorENovoPreservaCriador() {
		banco.createNativeQuery("insert into EVE_EVENTO (EVE_ID,EVE_NM,EVE_DESCRICAO,LOC_ID,EVE_CATEGORIA,EVE_CLASSIFICACAO_ETARIA,EVE_INICIO,EVE_TERMINO,EVE_SITUACAO) select 'LEGADO','Legado',EVE_DESCRICAO,LOC_ID,EVE_CATEGORIA,EVE_CLASSIFICACAO_ETARIA,EVE_INICIO,EVE_TERMINO,EVE_SITUACAO from EVE_EVENTO where EVE_ID='E1'").executeUpdate();
		var seguranca = mock(ISegurancaServico.class);
		when(seguranca.getUsuario()).thenReturn("bia");
		ReflectionTestUtils.setField(eventos, "seguranca", seguranca);
		var base = eventos.buscarPorIdentificador(id);
		var novo = eventos.incluir(new Evento(new EventoIdentificador("E2"), "Festival novo", base.getDescricao(),
				base.getCategoria(), base.getClassificacaoEtaria(), base.getLocal(), base.getInicio(), base.getTermino(),
				Optional.empty(), Optional.empty(), Optional.empty()));
		when(seguranca.getUsuario()).thenReturn("a");
		eventos.alterar(novo);
		recarregar();
		assertEquals("a", eventosJpa.findById("LEGADO").orElseThrow().getOrganizador());
		assertEquals("bia", eventosJpa.findById("E2").orElseThrow().getOrganizador());
	}

	@Test
	void autorizacaoValeApenasParaTitularEventoCategoriaEPeriodoAprovados() {
		var repo = new AutorizacaoDeCategoriaEspecialRepositorio(pedidosDeAutorizacao, eventosJpa);
		var evento = new school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador("E1");
		var pedido = repo.incluir(new AutorizacaoDeCategoriaEspecial(Optional.empty(), evento, "ana", "MEIA", "doc1", Optional.empty()));
		var fim = agora.plusSeconds(60);
		repo.alterar(pedido.decidir(new AutorizacaoDeCategoriaEspecial.Decisao("a", agora,
				Optional.of(new AutorizacaoDeCategoriaEspecial.Vigencia(agora, fim)), Optional.empty())));
		recarregar();
		assertTrue(repo.possuiAutorizacaoVigente("ana", evento, "MEIA", agora));
		assertFalse(repo.possuiAutorizacaoVigente("ana", evento, "MEIA", fim));
		assertFalse(repo.possuiAutorizacaoVigente("ana", new school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador("E2"), "MEIA", agora));
		assertFalse(repo.possuiAutorizacaoVigente("bia", evento, "MEIA", agora));
		assertFalse(repo.possuiAutorizacaoVigente("ana", evento, "VIP", agora));
	}

	@Test
	void preservaAvaliacaoEDecisaoMesmoDepoisDeRetirarDaMedia() {
		var posts = new PublicacaoRepositorio(publicacoesJpa, eventosJpa);
		var denuncias = new DenunciaRepositorio(denunciasJpa, publicacoesJpa, posts);
		var avaliacao = posts.incluir(new Publicacao(Optional.empty(), id, "ana", Publicacao.Tipo.AVALIACAO,
				"Boa música", Optional.empty(), Optional.of(4), false, false, List.of()));
		var denuncia = denuncias.incluir(new Denuncia(Optional.empty(), avaliacao.identificador().orElseThrow(),
				"bia", "Revisar", agora, Optional.empty()));
		var decisao = new DecisaoModeracao(denuncia.identificador().orElseThrow(), DecisaoModeracao.Acao.MANTER, "a", "Verificado", agora);
		denuncias.registrarDecisao(denuncia, denuncia.decidir(decisao.acao()), avaliacao.moderar(decisao));
		var codigo = school.cesar.bilhetepass.dominio.vendas.pedido.CodigoValidacao.gerar();
		var ingresso = new PedidoIngressoJpa(null, "PISTA", null, java.math.BigDecimal.TEN,
				"Ana", "ana@exemplo.com", codigo.toString(), false,
				school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoIngresso.UTILIZADO, List.of(),
				List.of(new CheckinJpa(agora, "operador", null, null)));
		pedidos.saveAndFlush(new PedidoJpa(null, "bia", "E1", null, java.math.BigDecimal.ZERO, agora,
				school.cesar.bilhetepass.dominio.vendas.pedido.SituacaoPedido.APROVADO, null, false, List.of(ingresso)));
		var contatos = new ContatoUsuarioConsulta("exemplo.com");
		var presenca = new school.cesar.bilhetepass.infraestrutura.comunidade.ConsultaComunidade(pedidos,
				mock(school.cesar.bilhetepass.infraestrutura.atendimento.chamado.IEquipeRepositorioJpa.class), contatos);
		assertTrue(presenca.compareceu(id, "ana"));
		assertFalse(presenca.compareceu(id, "bia"));
		var repo = new PedidoRepositorio(pedidos);
		ReflectionTestUtils.setField(repo, "integracao", new IntegracaoPedido(banco,
				mock(MovimentacaoOferta.class), publicacoesJpa, contatos, Clock.systemUTC()));
		var compra = repo.buscarPorCodigoValidacao(codigo).orElseThrow();
		repo.alterar(compra.reverterCheckin(codigo, "operador", agora.plusSeconds(60)));
		assertFalse(presenca.compareceu(id, "ana"));
		recarregar();
		var salvo = posts.buscarAvaliacao(id, "ana").orElseThrow();
		assertFalse(salvo.visivel());
		assertTrue(Publicacao.mediaPublica(id, List.of(salvo)).isEmpty());
		assertEquals(4, salvo.nota().orElseThrow());
		assertEquals(List.of(decisao), salvo.historico());
		assertEquals(Optional.of(decisao.acao()), denuncias.buscarPorIdentificador(decisao.denuncia().orElseThrow()).decisao());
	}

	@Test
	void cortesiaConsomeCotaEVagaEEmiteIngressoNominalSemLote() {
		var locais = mock(ILocalConsulta.class);
		when(locais.buscarCapacidade(any())).thenReturn(10);
		var movimento = new MovimentacaoOferta(banco, eventos, pedidos, fila, locais, Clock.systemUTC(), new ContatoUsuarioConsulta("exemplo.com"));
		var seguranca = mock(ISegurancaServico.class);
		when(seguranca.getUsuario()).thenReturn("a");
		var servico = new OfertaDeIngressosServico(seguranca, eventos, movimento, locais);
		servico.definirCota(id, 1);
		servico.emitirCortesia(id, "ana");
		recarregar();
		assertEquals(1, eventos.buscarPorIdentificador(id).getCortesiasEmitidas());
		assertEquals(9, movimento.vagasDisponiveis(id));
		assertEquals("ana@exemplo.com", pedidos.findAll().getFirst().getIngressos().getFirst().getTitularContato());
		assertThrows(IllegalStateException.class, () -> servico.emitirCortesia(id, "bia"));
		assertEquals(1, pedidos.count());
	}
}
