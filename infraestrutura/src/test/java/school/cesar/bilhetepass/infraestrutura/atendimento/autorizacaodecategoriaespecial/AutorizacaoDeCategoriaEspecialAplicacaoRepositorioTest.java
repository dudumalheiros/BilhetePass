package school.cesar.bilhetepass.infraestrutura.atendimento.autorizacaodecategoriaespecial;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;
import school.cesar.bilhetepass.aplicacao.atendimento.autorizacaodecategoriaespecial.AutorizacaoDeCategoriaEspecialConsulta;

@DataJpaTest
class AutorizacaoDeCategoriaEspecialAplicacaoRepositorioTest {
	@Autowired IAutorizacaoDeCategoriaEspecialRepositorioJpa dados;
	@Autowired JdbcTemplate sql;

	@Test
	void pesquisaRespeitaEscopoEVisibilidade() {
		for (String id : java.util.List.of("E1", "E2")) {
			sql.update("insert into EVE_EVENTO (EVE_ID,EVE_NM,EVE_DESCRICAO,LOC_ID,EVE_CATEGORIA,EVE_CLASSIFICACAO_ETARIA,EVE_INICIO,EVE_TERMINO,EVE_SITUACAO) values (?,?,'Evento','L1','SHOW','LIVRE',current_timestamp,current_timestamp,'PUBLICADO')", id, id);
		}
		sql.update("insert into EQU_EQUIPE (EQU_USUARIO,EVE_ID) values ('equipe','E1')");
		var seguranca = mock(ISegurancaServico.class);
		var repo = new AutorizacaoDeCategoriaEspecialAplicacaoRepositorio(dados, seguranca);
		var consulta = new AutorizacaoDeCategoriaEspecialConsulta(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
		for (String comprador : java.util.List.of("ana", "bia")) {
			for (String evento : java.util.List.of("E1", "E2")) {
				sql.update("insert into AUT_AUTORIZACAO_CATEGORIA (EVE_ID,AUT_COMPRADOR,AUT_CATEGORIA,AUT_REFERENCIA_COMPROVANTE,AUT_SITUACAO) values (?,?,'MEIA','doc','EM_ANALISE')", evento, comprador);
			}
		}
		when(seguranca.getUsuario()).thenReturn("ana");
		assertEquals(2, repo.pesquisar(consulta).getTotal());
		assertTrue(repo.pesquisar(consulta).getProjecoes().stream().allMatch(a -> a.comprador().equals("ana")));
		when(seguranca.getUsuario()).thenReturn("equipe");
		assertEquals(2, repo.pesquisar(consulta).getTotal());
		assertTrue(repo.pesquisar(consulta).getProjecoes().stream().allMatch(a -> a.evento().equals("E1")));
	}
}
