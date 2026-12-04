import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import * as QRCode from 'qrcode';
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
  protected readonly qrCodes = signal<Record<string, string>>({});

  constructor() {
    for (const ingresso of this.ingressos) {
      if (ingresso.situacao === 'VALIDO' && ingresso.codigoValidacao) {
        QRCode.toDataURL(ingresso.codigoValidacao, { width: 160, margin: 1 }).then(url =>
          this.qrCodes.update(atual => ({ ...atual, [this.chave(ingresso)]: url })),
        );
      }
    }
  }

  protected chave(ingresso: IngressoProjecao): string {
    return `${ingresso.pedido}-${ingresso.ingresso}`;
  }
}
