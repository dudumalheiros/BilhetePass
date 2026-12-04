import { Component, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Evento, loteVazio } from '../evento';

@Component({
  selector: 'app-evento-formulario',
  imports: [FormsModule],
  templateUrl: './formulario.component.html',
  styleUrl: './formulario.component.scss',
})
export class FormularioComponent {
  readonly evento = input.required<Evento>();
  readonly identificadorEditavel = input(true);
  readonly rotuloAcao = input('Salvar');
  readonly salvar = output<Evento>();
  readonly voltar = output<void>();

  protected acrescentarLote() {
    this.evento().lotes.push(loteVazio());
  }

  protected removerLote(indice: number) {
    this.evento().lotes.splice(indice, 1);
  }

  protected enviar() {
    this.salvar.emit(this.evento());
  }
}
