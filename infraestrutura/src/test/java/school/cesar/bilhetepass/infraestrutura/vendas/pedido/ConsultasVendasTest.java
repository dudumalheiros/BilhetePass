package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import school.cesar.bilhetepass.dominio.eventos.evento.CategoriaEvento;
import school.cesar.bilhetepass.dominio.eventos.evento.ClassificacaoEtaria;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Email;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.infraestrutura.atendimento.chamado.EquipeJpa;
import school.cesar.bilhetepass.infraestrutura.atendimento.chamado.IEquipeRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoRepositorio;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;

@DataJpaTest
class ConsultasVendasTest {
	private static final ZoneId FUSO = ZoneId.systemDefault();
	private static final LocalDateTime INICIO = LocalDateTime.parse("2027-03-15T20:00");

	@Autowired
	private IEventoRepositorioJpa eventoRepositorioJpa;
	@Autowired
	private IEquipeRepositorioJpa equipeRepositorioJpa;

	@BeforeEach
	void configurar() {
		new EventoRepositorio(eventoRepositorioJpa).incluir(new Evento(
				new school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador("E1"), "Rock", "Descrição",
				CategoriaEvento.SHOW, ClassificacaoEtaria.LIVRE, new LocalIdentificador("L1"), INICIO,
				INICIO.plusHours(3), Optional.empty(), Optional.empty(), Optional.empty()));
		equipeRepositorioJpa.save(new EquipeJpa("porteiro", "E1"));
	}

	@Test
	void buscaOPeriodoDoEventoEAbrePortariaDuasHorasAntes() {
		var consulta = new EventoConsulta(eventoRepositorioJpa);

		var periodo = consulta.buscarPeriodo(new EventoIdentificador("E1"));

		assertEquals(INICIO.atZone(FUSO).toInstant(), periodo.getInicio());
		assertEquals(INICIO.plusHours(3).atZone(FUSO).toInstant(), periodo.getTermino());
		assertEquals(INICIO.minusHours(2).atZone(FUSO).toInstant(), periodo.getAberturaPortaria());
	}

	@Test
	void periodoDeEventoInexistenteEhRejeitado() {
		var consulta = new EventoConsulta(eventoRepositorioJpa);

		assertThrows(NoSuchElementException.class, () -> consulta.buscarPeriodo(new EventoIdentificador("E9")));
	}

	@Test
	void reconheceAEquipeDeEntradaDoEvento() {
		var consulta = new EquipeEntradaConsulta(equipeRepositorioJpa);

		assertTrue(consulta.integraEquipe("porteiro", new EventoIdentificador("E1")));
		assertFalse(consulta.integraEquipe("porteiro", new EventoIdentificador("E2")));
		assertFalse(consulta.integraEquipe("carlos", new EventoIdentificador("E1")));
		assertTrue(consulta.integraAlgumaEquipe("porteiro"));
		assertFalse(consulta.integraAlgumaEquipe("carlos"));
	}

	@Test
	void derivaOEmailDoUsuarioDoLogin() {
		var consulta = new ContatoUsuarioConsulta("exemplo.com");

		assertEquals(Optional.of(new Email("ana@exemplo.com")), consulta.buscarEmail("ana"));
		assertTrue(consulta.buscarEmail("nome com espaço").isEmpty());
	}
}
