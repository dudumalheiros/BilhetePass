import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Denuncia } from '../../compartilhado/consultas';
import { PaginaOperacao, Pesquisa } from '../../compartilhado/pagina-operacao';
@Component({
  selector: 'app-denuncias',
  imports: [RouterLink],
  templateUrl: './pesquisa.component.html',
  styleUrl: '../../compartilhado/operacoes.scss',
})
export class PesquisaComponent extends PaginaOperacao<Pesquisa<Denuncia>> {}
