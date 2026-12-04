import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { classeSeloIngresso, IngressoProjecao, ROTULOS_SITUACAO_INGRESSO } from '../ingresso';

@Component({
  selector: 'app-meus-ingressos',
  imports: [DatePipe, RouterLink],
  templateUrl: './meus-ingressos.component.html',
  styleUrl: './meus-ingressos.component.scss',
})
export class MeusIngressosComponent {
  protected readonly ingressos = inject(ActivatedRoute).snapshot.data['ingressos'] as IngressoProjecao[];
  protected readonly rotulos = ROTULOS_SITUACAO_INGRESSO;
  protected readonly classeSelo = classeSeloIngresso;
}
