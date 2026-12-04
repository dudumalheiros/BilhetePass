import { Component, computed, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Evento, LocalProjecao, loteVazio } from '../evento';

@Component({
  selector: 'app-evento-formulario',
  imports: [FormsModule],
  templateUrl: './formulario.component.html',
  styleUrl: './formulario.component.scss',
})
export class FormularioComponent {
  readonly evento = input.required<Evento>();
  readonly locais = input<LocalProjecao[]>([]);
  readonly identificadorEditavel = input(true);
  readonly rotuloAcao = input('Salvar rascunho');
  readonly podePublicar = input(false);
  readonly salvar = output<Evento>();
  readonly publicar = output<void>();
  readonly voltar = output<void>();

  private readonly versao = signal(0);

  protected readonly localEscolhido = computed(() => {
    this.versao();
    return this.locais().find(local => local.identificador === this.evento().local);
  });

  protected readonly somaDosLotes = computed(() => {
    this.versao();
    return this.evento().lotes.reduce((soma, lote) => soma + Number(lote.quantidade || 0), 0);
  });

  protected readonly possuiLoteVigente = computed(() => {
    this.versao();
    const hoje = new Date().toISOString().slice(0, 10);
    return this.evento().lotes.some(lote => lote.vigencia.fim >= hoje && lote.vigencia.inicio !== '');
  });

  protected readonly capacidadeExcedida = computed(() => {
    const local = this.localEscolhido();
    return local !== undefined && this.somaDosLotes() > local.capacidade;
  });

  protected readonly dadosPreenchidos = computed(() => {
    this.versao();
    const evento = this.evento();
    return evento.identificador !== '' && evento.nome !== '' && evento.data !== '';
  });

  protected readonly publicavel = computed(
    () =>
      this.dadosPreenchidos() &&
      this.localEscolhido() !== undefined &&
      this.possuiLoteVigente() &&
      !this.capacidadeExcedida()
  );

  protected mudou() {
    this.versao.update(v => v + 1);
  }

  protected acrescentarLote() {
    this.evento().lotes.push(loteVazio());
    this.mudou();
  }

  protected removerLote(indice: number) {
    this.evento().lotes.splice(indice, 1);
    this.mudou();
  }

  protected enviar() {
    this.salvar.emit(this.evento());
  }
}
