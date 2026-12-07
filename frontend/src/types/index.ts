export type DiaSemana = "Seg" | "Ter" | "Qua" | "Qui" | "Sex" | "Sáb" | "Dom";
export type TipoColeta = "seletiva" | "organica";

export interface Regiao {
    nome: string;
}

export interface Bairro {
    id: number;
    slug: string;
    codigoIbge: string | null;
    nome: string;
    regiao: Regiao | null;

    diasSeletiva: string[];
    diasOrganica: string[];

    turnoSeletiva: Record<string, string[]>;
    turnoOrganica: Record<string, string[]>;
}
export interface MaterialDTO {
    id: number;
    slug: string;
    nome: string;
    origem: string;
    composicao: string;
    urlImagem: string | null;
    orientacao: string;
    corLixeira: string;
    corHex: string;
    palavrasChave: string[];
}

export interface Material{
    id: string;
    titulo: string;
    keywords: string[];
    origem: string;
    composicao: string;
    corLixeira: string;
    corHex: string;
    orientacao: string;
    urlImg?: string;
}
export interface BairroResumo {
    slug: string;
    nome: string;
}

export interface ContatoPontoColeta {
    email: string | null;
    telefone: string | null;
    instagram: string | null;
}

export interface PontoColetaDTO {
    id: number;
    slug: string;
    nome: string;
    endereco: string;
    horario: string;
    observacoes: string | null;
    urlImagem: string | null;
    latitude: number;
    longitude: number;
    bairro: BairroResumo | null;
    bairrosProximos: string[];
    materiaisAceitos: string[];
    contato: ContatoPontoColeta | null;
}

export interface PontoColeta{
    id: string;
    nome: string;
    endereco: string;
    bairro: string;
    bairrosProximos: string[];
    materiaisAceitos: string[];
    horarioFuncionamento: string;
    latitude: number;
    longitude: number;
    urlImg: string;
    observacoes?: string | null;
    contato?: ContatoPontoColeta | null;
}