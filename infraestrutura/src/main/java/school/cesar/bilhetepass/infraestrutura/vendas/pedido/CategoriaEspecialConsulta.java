package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.util.Objects;

import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.vendas.pedido.spi.ICategoriaEspecialConsulta;

@Component
public class CategoriaEspecialConsulta implements ICategoriaEspecialConsulta {
	@Override
	public boolean possuiAutorizacao(String comprador, String categoria) {
		Objects.requireNonNull(comprador);
		Objects.requireNonNull(categoria);

		return false;
	}
}
