package school.cesar.bilhetepass.infraestrutura.espacos;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "ESP_ESPACO")
public class EspacoJpa {
	@Id
	@Column(name = "ESP_ID", updatable = false)
	@NotNull
	@Size(max = 40)
	String id;

	@Column(name = "ESP_NM")
	@NotNull
	@Size(max = 100)
	String nome;

	@Column(name = "ESP_CIDADE")
	@NotNull
	@Size(max = 100)
	String cidade;

	@Column(name = "ESP_CAPACIDADE")
	@NotNull
	int capacidade;

	@Column(name = "ESP_VALOR_HORA")
	@NotNull
	BigDecimal valorHora;

	protected EspacoJpa() {
	}
}
