import { Curiosity } from '../models/curiosity.model';

export const MOCK_CURIOSITIES: Curiosity[] = [
  {
    id: 'c1',
    title: 'A "Sagrada Trindade" do Texas',
    body: 'O verdadeiro churrasco texano gira em torno de três cortes: brisket, costela bovina e linguiça. Em joints tradicionais, é tudo o que você encontra no menu — servido em papel manteiga, sem talheres.',
    category: 'Tradição',
    icon: '🥩',
  },
  {
    id: 'c2',
    title: 'Madeira é tempero',
    body: 'Texanos juram pela post oak (carvalho-pós), uma madeira de queima limpa e sabor suave. Nogueira e pecan também são usadas, mas raramente mesquite — considerada agressiva demais para 12 horas de defumação.',
    category: 'Técnica',
    icon: '🪵',
  },
  {
    id: 'c3',
    title: 'O "Texas Crutch"',
    body: 'Para vencer o "stall" (platô de temperatura por volta dos 70°C), pitmasters embrulham a carne em papel manteiga. O método acelera a cocção sem destruir a casca caramelizada (bark).',
    category: 'Técnica',
    icon: '📦',
  },
  {
    id: 'c4',
    title: 'Sal e pimenta bastam',
    body: 'O famoso "Dalmatian rub" — partes iguais de sal e pimenta-do-reino — é a marca registrada da Central Texas. Nada de açúcar ou molhos: a fumaça e o tempo fazem o resto.',
    category: 'Tempero',
    icon: '🧂',
  },
  {
    id: 'c5',
    title: 'A fila é parte do ritual',
    body: 'Na Franklin Barbecue, em Austin, é normal ficar 3 horas na fila. Quando o brisket acaba, fecham — não importa que horas sejam. O lema: qualidade nunca, jamais, depois das 14h.',
    category: 'Cultura',
    icon: '🕒',
  },
  {
    id: 'c6',
    title: 'Anel rosa = boa fumaça',
    body: 'O "smoke ring" rosado logo abaixo da casca é um sinal estético da defumação bem-feita: resulta da reação do óxido nítrico da fumaça com a mioglobina. Não muda o sabor, mas é orgulho do pitmaster.',
    category: 'Ciência',
    icon: '🎯',
  },
];
