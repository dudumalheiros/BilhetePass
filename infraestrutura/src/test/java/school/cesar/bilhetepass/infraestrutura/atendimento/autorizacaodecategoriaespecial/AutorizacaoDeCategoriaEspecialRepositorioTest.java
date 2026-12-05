package school.cesar.bilhetepass.infraestrutura.atendimento.autorizacaodecategoriaespecial;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.AutorizacaoIdentificador;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;

@DataJpaTest
class AutorizacaoDeCategoriaEspecialRepositorioTest {
	@Autowired IAutorizacaoDeCategoriaEspecialRepositorioJpa dados;
	@Autowired IEventoRepositorioJpa eventos;

	@Test
	void identificadorInexistenteOuInvalido() {
		var repo = new AutorizacaoDeCategoriaEspecialRepositorio(dados, eventos);
		for (var valor : java.util.List.of("999", "abc")) {
			var id = new AutorizacaoIdentificador(valor);
			assertFalse(repo.existePorIdentificador(id));
			assertThrows(AgregadoInexistenteExcecao.class, () -> repo.buscarPorIdentificador(id));
		}
	}
}
