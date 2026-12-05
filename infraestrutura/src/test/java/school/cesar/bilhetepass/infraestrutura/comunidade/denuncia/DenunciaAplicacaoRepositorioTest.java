package school.cesar.bilhetepass.infraestrutura.comunidade.denuncia;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;
import school.cesar.bilhetepass.aplicacao.comunidade.denuncia.DenunciaConsulta;

@DataJpaTest
class DenunciaAplicacaoRepositorioTest {
	@Autowired IDenunciaRepositorioJpa dados;
	@Autowired JdbcTemplate sql;

	@Test
	void pesquisaRespeitaEscopoEVisibilidade() {
		for (String id : java.util.List.of("E1", "E2")) {
			sql.update("insert into EVE_EVENTO (EVE_ID,EVE_NM,EVE_DESCRICAO,LOC_ID,EVE_CATEGORIA,EVE_CLASSIFICACAO_ETARIA,EVE_INICIO,EVE_TERMINO,EVE_SITUACAO) values (?,?,'Evento','L1','SHOW','LIVRE',current_timestamp,current_timestamp,'PUBLICADO')", id, id);
		}
		sql.update("insert into EQU_EQUIPE (EQU_USUARIO,EVE_ID) values ('equipe','E1')");
		var seguranca = mock(ISegurancaServico.class);
		var repo = new DenunciaAplicacaoRepositorio(dados, seguranca);
		var consulta = new DenunciaConsulta(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
		for (String evento : java.util.List.of("E1", "E2")) {
			sql.update("insert into PUB_PUBLICACAO (EVE_ID,PUB_AUTOR,PUB_TIPO,PUB_TEXTO,PUB_OFICIAL,PUB_PRESENCA_REVERTIDA) values (?,'ana','COMENTARIO','Texto',false,false)", evento);
		}
		sql.update("insert into DEN_DENUNCIA (PUB_ID,DEN_DENUNCIANTE,DEN_MOTIVO,DEN_RECEBIDA_EM) select PUB_ID,'ana','motivo',current_timestamp from PUB_PUBLICACAO");
		when(seguranca.getUsuario()).thenReturn("ana");
		assertEquals(0, repo.pesquisar(consulta).getTotal());
		when(seguranca.getUsuario()).thenReturn("equipe");
		assertEquals(1, repo.pesquisar(consulta).getTotal());
		assertEquals("E1", repo.pesquisar(consulta).getProjecoes().getFirst().evento());
	}
}
