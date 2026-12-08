package school.cesar.bilhetepass.infraestrutura.comunicacao;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi.ICompradoresConsulta;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi.IEquipeConsulta;
import school.cesar.bilhetepass.infraestrutura.atendimento.chamado.EquipeJpaId;
import school.cesar.bilhetepass.infraestrutura.atendimento.chamado.IEquipeRepositorioJpa;

// Consulta somente leitura às tabelas de equipe e de vendas, sem acoplar o subdomínio aos agregados delas.
@Component
public record ConsultaComunicacao(IEquipeRepositorioJpa equipe, JdbcTemplate jdbc)
		implements IEquipeConsulta, ICompradoresConsulta {
	@Override
	public boolean integraEquipe(String usuario, String evento) {
		return equipe.existsById(new EquipeJpaId(usuario, evento));
	}

	@Override
	public boolean integraAlgumaEquipe(String usuario) {
		return equipe.existsByUsuario(usuario);
	}

	@Override
	public List<String> organizadores() {
		return jdbc.query("select distinct EQU_USUARIO from EQU_EQUIPE order by EQU_USUARIO",
				(rs, i) -> rs.getString(1));
	}

	@Override
	public List<String> compradoresDoLote(String evento, String lote) {
		return jdbc.query("""
				select distinct p.PED_COMPRADOR from ING_INGRESSO i
				join PED_PEDIDO p on p.PED_ID = i.PED_ID
				where p.EVE_ID = ? and i.LOT_ID = ? and p.PED_SITUACAO = 'APROVADO'
				order by p.PED_COMPRADOR
				""", (rs, i) -> rs.getString(1), evento, lote);
	}
}
