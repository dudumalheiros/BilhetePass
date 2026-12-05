package school.cesar.bilhetepass.infraestrutura.comunidade.denuncia;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.DenunciaIdentificador;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.IEventoRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.comunidade.publicacao.*;

@DataJpaTest
class DenunciaRepositorioTest {
	@Autowired IDenunciaRepositorioJpa dados;
	@Autowired IEventoRepositorioJpa eventos;
	@Autowired IPublicacaoRepositorioJpa posts;

	@Test
	void identificadorInexistenteOuInvalido() {
		var repo = new DenunciaRepositorio(dados, posts, new PublicacaoRepositorio(posts, eventos));
		for (var valor : java.util.List.of("999", "abc")) {
			var id = new DenunciaIdentificador(valor);
			assertFalse(repo.existePorIdentificador(id));
			assertThrows(AgregadoInexistenteExcecao.class, () -> repo.buscarPorIdentificador(id));
		}
	}
}
