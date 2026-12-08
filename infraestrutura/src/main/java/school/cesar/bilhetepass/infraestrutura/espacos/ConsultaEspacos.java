package school.cesar.bilhetepass.infraestrutura.espacos;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.espacos.locacao.Locacao;
import school.cesar.bilhetepass.dominio.espacos.locacao.spi.IEspacoConsulta;
import school.cesar.bilhetepass.dominio.espacos.locacao.spi.IGatewayPagamento;

// Catálogo de espaços somente leitura e gateway de pagamento simulado.
@Component
public record ConsultaEspacos(IEspacoRepositorioJpa dados) implements IEspacoConsulta, IGatewayPagamento {
	@Override
	public Optional<Espaco> buscar(String codigo) {
		return dados.findById(codigo).map(ConsultaEspacos::paraEspaco);
	}

	@Override
	public List<Espaco> listar() {
		return dados.findAll().stream().map(ConsultaEspacos::paraEspaco)
				.sorted(java.util.Comparator.comparing(Espaco::nome)).toList();
	}

	@Override
	public String cobrar(Locacao.FormaPagamento forma, Dinheiro valor) {
		// Simulação: nenhuma cobrança real é feita.
		return "PAG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
	}

	private static Espaco paraEspaco(EspacoJpa j) {
		return new Espaco(j.id, j.nome, j.cidade, j.capacidade, new Dinheiro(j.valorHora));
	}
}
