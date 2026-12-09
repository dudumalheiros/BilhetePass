import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { of } from 'rxjs';
import { ServicoAutenticacao } from '../../../d5';
import { PesquisaComponent } from './pesquisa.component';
import { Conversa } from '../../compartilhado/consultas';

async function abrir(
  logado: boolean,
  compareceu: boolean,
  minha: Conversa['minha'] = null,
  encerrado = false,
  projecoes: Conversa['lista']['resultado']['projecoes'] = [],
) {
  const recurso: Conversa = {
    lista: {
      consulta: { indicePagina: 0, tamanhoPagina: 10 },
      resultado: { projecoes, total: projecoes.length },
    },
    eventos: [{ identificador: 'E1', nome: 'Festival' }],
    eventoIndisponivel: false,
    evento: 'E1',
    media: { media: null },
    permissoes: { equipe: false, compareceu, organizador: false, encerrado },
    minha,
  };
  await TestBed.configureTestingModule({
    imports: [PesquisaComponent],
    providers: [
      provideRouter([]),
      provideHttpClient(),
      {
        provide: ActivatedRoute,
        useValue: {
          data: of({ recurso }),
          snapshot: { queryParamMap: convertToParamMap({ evento: 'E1' }) },
        },
      },
      {
        provide: ServicoAutenticacao,
        useValue: { autenticado: () => logado, usuarioAtual: () => (logado ? 'u' : null) },
      },
    ],
  }).compileComponents();
  const fixture = TestBed.createComponent(PesquisaComponent);
  await fixture.whenStable();
  return fixture.nativeElement as HTMLElement;
}
describe('Comunidade do evento', () => {
  it('permite consultar a página pública sem oferecer edição anônima', async () => {
    const pagina = await abrir(false, false);
    const seletor = pagina.querySelector<HTMLSelectElement>('select[name="evento"]')!;
    expect(Array.from(seletor.options, (opcao) => opcao.value)).toEqual(['', 'E1']);
    expect(seletor.value).toBe('E1');
    expect(pagina.textContent).toContain('Entrar para participar');
    expect(pagina.querySelector('[name="nota"]')).toBeNull();
  });
  it('não aceita perguntas depois do término do evento', async () => {
    const pagina = await abrir(true, true, null, true);
    expect(pagina.querySelector('textarea[name="texto"]')).toBeNull();
    expect(pagina.textContent).toContain('Este evento já terminou');
    expect(pagina.querySelector('[name="nota"]')).not.toBeNull();
  });
  it('não oferece denúncia de avaliações, nem da própria', async () => {
    const avaliacao = {
      identificador: '7',
      evento: 'E1',
      tipo: 'AVALIACAO',
      autor: 'u',
      texto: 'Show excelente',
      respostaA: null,
      nota: 5,
      oficial: false,
    };
    const pagina = await abrir(true, true, null, false, [avaliacao, { ...avaliacao, identificador: '8', autor: 'm' }]);
    const botoes = Array.from(pagina.querySelectorAll('article button'), (b) => b.textContent?.trim());
    expect(botoes).not.toContain('Denunciar');
    expect(botoes).not.toContain('Ocultar avaliação');
  });
  it('oferece somente perguntas enquanto o evento não termina', async () => {
    const pagina = await abrir(true, false);
    expect(pagina.querySelector('textarea[name="texto"]')).not.toBeNull();
    expect(pagina.querySelector('select[name="tipo"]')).toBeNull();
    expect(pagina.textContent).not.toContain('Comentário');
  });
  it('abre o formulário de avaliação para o titular com presença', async () => {
    const pagina = await abrir(true, true);
    expect(pagina.querySelector('[name="nota"]')).not.toBeNull();
  });
  it('mantém a avaliação retirada no histórico e fora da média', async () => {
    const pagina = await abrir(true, false, {
      identificador: '1',
      nota: 4,
      comentario: 'Gostei do show',
      visivel: false,
    });
    expect(pagina.textContent).toContain('Preservada no histórico');
    expect(pagina.textContent).toContain('Gostei do show');
    expect(pagina.textContent).toContain('Sem avaliações');
    expect(pagina.querySelector('[name="nota"]')).toBeNull();
  });
});
