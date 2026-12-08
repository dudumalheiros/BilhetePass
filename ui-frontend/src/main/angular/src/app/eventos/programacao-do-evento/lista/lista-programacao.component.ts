import { Component, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Apresentacao } from '../programacao';

/** Programação publicada, somente leitura, na ordem recebida do backend (cronológica). */
@Component({
  selector: 'app-lista-programacao',
  imports: [DatePipe],
  templateUrl: './lista-programacao.component.html',
  styleUrl: './lista-programacao.component.scss',
})
export class ListaProgramacaoComponent {
  readonly apresentacoes = input.required<Apresentacao[]>();
  readonly vazia = input('A programação deste evento ainda não foi divulgada.');
}
