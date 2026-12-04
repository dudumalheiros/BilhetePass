package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IEstornoRepositorioJpa extends JpaRepository<EstornoJpa, Long> {
	int countByPedido(Long pedido);
}
