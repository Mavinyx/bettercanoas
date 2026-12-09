import type { PontoColeta } from "../types";

export interface CooperativaInfo {
  id: string;
  nome: string;
  sigla?: string;
  endereco: string;
  bairro: string;
  bairroSlug: string;
  latitude: number;
  longitude: number;
  materiaisAceitos: string[];
  detalhes: string;
}

export const COOPERATIVAS_CANOAS: CooperativaInfo[] = [
  {
    id: "cooarlas",
    nome: "Cooarlas — Cooperativa Amigos e Amigas Solidárias",
    sigla: "Cooarlas",
    endereco: "Rua Bela Vista, 14",
    bairro: "Guajuviras",
    bairroSlug: "guajuviras",
    latitude: -29.8859803,
    longitude: -51.1357184,
    materiaisAceitos: ["papel-papelao", "plastico", "vidro", "metal", "oleo-cozinha"],
    detalhes:
      "Originada da Associação de Reciclagem de Lixo Amigas Solidárias (criada em 1999), conta com mais de 37 cooperados.",
  },
  {
    id: "coopcamate",
    nome: "Coopcamate — Cooperativa de Catadores de Material Reciclável de Canoas",
    sigla: "Coopcamate",
    endereco: "Rua Dom Pedrito, 800",
    bairro: "Mathias Velho",
    bairroSlug: "mathias-velho",
    latitude: -29.8995228,
    longitude: -51.2297726,
    materiaisAceitos: ["papel-papelao", "plastico", "vidro", "metal", "oleo-cozinha"],
    detalhes:
      "Originou-se da Associação de Carroceiros e Catadores de Material Reciclável de Canoas, criada em 1983.",
  },
  {
    id: "coopermag",
    nome: "Coopermag — Cooperativa de Reciclagem União Faz a Força",
    sigla: "Coopermag",
    endereco: "Rua Berto Círio, 3370",
    bairro: "São Luís",
    bairroSlug: "sao-luis",
    latitude: -29.885207,
    longitude: -51.1838479,
    materiaisAceitos: ["papel-papelao", "plastico", "vidro", "metal", "oleo-cozinha"],
    detalhes:
      "Originou-se da Associação de Triagem e Reciclagem Mato Grande, constituída em 2002 por um grupo de mulheres.",
  },
  {
    id: "renascer",
    nome: "Cooperativa Renascer",
    endereco: "Estrada do Nazário, 3303",
    bairro: "Guajuviras",
    bairroSlug: "guajuviras",
    latitude: -29.9047503,
    longitude: -51.1296956,
    materiaisAceitos: ["papel-papelao", "plastico", "vidro", "metal", "oleo-cozinha"],
    detalhes:
      "Grupo mais antigo de catadores do município (desde 1976), com cerca de 30 cooperados.",
  },
  {
    id: "maos-dadas",
    nome: "Cooperativa Mãos Dadas",
    endereco: "Rua Dois (Lot. Canoas Minha Terra II), 85",
    bairro: "Fátima",
    bairroSlug: "fatima",
    latitude: -29.9494907,
    longitude: -51.1999928,
    materiaisAceitos: ["papel-papelao", "plastico", "vidro", "metal", "oleo-cozinha"],
    detalhes:
      "Originou-se do assentamento das obras da rodovia 448 e conta com aproximadamente 21 cooperados.",
  },
  {
    id: "mato-grande-canoense",
    nome: "Cooperativa Mato Grande Canoense",
    endereco: "Rua Dona Maria Isabel, 1633",
    bairro: "Mato Grande",
    bairroSlug: "mato-grande",
    latitude: -29.9213126,
    longitude: -51.2182351,
    materiaisAceitos: ["papel-papelao", "plastico", "vidro", "metal", "oleo-cozinha"],
    detalhes: "Atua na triagem e reciclagem com aproximadamente 25 cooperados.",
  },
  {
    id: "coopersol",
    nome: "Coopersol",
    endereco: "Rua José Pagliarini, 506",
    bairro: "Niterói",
    bairroSlug: "niteroi",
    latitude: -29.9578134,
    longitude: -51.1567146,
    materiaisAceitos: ["papel-papelao", "plastico", "vidro", "metal", "oleo-cozinha"],
    detalhes: "Atua na coleta e triagem de recicláveis com cerca de 20 cooperados.",
  },
  {
    id: "coopertec",
    nome: "Coopertec",
    endereco: "Rua Piauí, 292",
    bairro: "Niterói",
    bairroSlug: "niteroi",
    latitude: -29.9591446,
    longitude: -51.1644785,
    materiaisAceitos: ["eletroeletronicos"],
    detalhes:
      "Trabalha há mais de 8 anos na reciclagem de resíduos eletrônicos e eletrodomésticos.",
  },
];

export const COOPERATIVAS_PONTOS: PontoColeta[] = COOPERATIVAS_CANOAS.map(
  (coop) => ({
    id: `cooperativa-${coop.id}`,
    nome: coop.nome,
    endereco: coop.endereco,
    bairro: coop.bairro,
    bairrosProximos: [coop.bairroSlug],
    materiaisAceitos: coop.materiaisAceitos,
    horarioFuncionamento:
      "Atuação conforme cronograma oficial da Coleta Seletiva em Canoas",
    latitude: coop.latitude,
    longitude: coop.longitude,
    urlImg: "",
    observacoes: coop.detalhes,
  })
);

export const COMO_DESCARTAR_SELETIVA: string[] = [
  "Aproveite ao máximo o conteúdo das embalagens antes de descartar.",
  "Passe um pouco de água de reúso nas embalagens para evitar insetos nas lixeiras e valorizar os materiais na triagem dos catadores.",
  "Mantenha papéis e papelão secos e sem amassar (jornais, revistas, folhas, cartolinas e rascunhos).",
  "Embale vidros quebrados e materiais cortantes com cuidado (coloque dentro de uma garrafa PET ou caixa Tetra Pak cortada e lacrada).",
  "Acondicione óleo de cozinha usado em garrafas PET bem fechadas e retire restos orgânicos de isopor, marmitex e embalagens Tetra Pak.",
  "Acomode tudo em sacos plásticos sem misturar com resíduos da coleta convencional e entregue nos dias do cronograma aos caminhões identificados da Coleta Seletiva.",
];
