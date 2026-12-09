# BetterCanoas

Plataforma web cívica e informativa de orientação sobre descarte de resíduos, coleta domiciliar e denúncias ambientais em Canoas (RS).

## Language

**BetterCanoas** (também grafado como **Better Canoas** na interface):
Iniciativa cívica e informativa independente voltada à orientação e conscientização sustentável em Canoas (RS), que não substitui os canais oficiais da **Prefeitura de Canoas**.

**Prefeitura de Canoas**:
Poder público municipal responsável pelos serviços oficiais de limpeza urbana, recolhimentos especiais via Secretaria de Meio Ambiente e atendimento oficial ao cidadão.

**Ponto de Coleta**:
Qualquer local cadastrado na plataforma para entrega voluntária de resíduos específicos, incluindo **Ecopontos**, instituições parceiras e pontos de recebimento especializado.
_Avoid_: Lixão, depósito

**Material**:
Categoria de resíduo catalogada no **BetterCanoas** com orientações de descarte, cor de lixeira e palavras-chave de busca, utilizada nos guias e na triagem de **Pontos de Coleta**.
_Avoid_: Tipo de lixo

**Ecoponto**:
Modalidade pública municipal de **Ponto de Coleta** destinada ao recebimento gratuito de pequenos volumes de entulho, podas, volumosos e recicláveis dentro dos limites de operação.

**Coleta Domiciliar**:
Serviço regular de recolhimento de resíduos porta a porta por bairro em Canoas, dividido entre **Coleta Seletiva** e **Coleta Orgânica**.
_Avoid_: Coleta de rua

**Coleta Seletiva**:
Modalidade de **Coleta Domiciliar** voltada ao recolhimento de materiais recicláveis previamente separados (como papel, plástico, vidro e metal).

**Coleta Orgânica**:
Modalidade de **Coleta Domiciliar** voltada ao recolhimento de resíduos orgânicos e rejeitos comuns.

**Denúncia**:
Registro feito por usuário autenticado no **BetterCanoas** sobre foco irregular de lixo em Canoas, validado por análise automatizada e exibido no mapa gamificado do município.
_Avoid_: Reclamação, chamado 156

**Denúncia**:
Registro georreferenciado feito por um usuário de um foco de descarte irregular de lixo, analisado por IA para determinar severidade, categoria e dano aplicado ao **Inimigo** do **Bairro** correspondente.

**Inimigo**:
Entidade gamificada associada a um **Bairro** que representa o acúmulo de descarte irregular naquela localidade, possuindo pontos de vida (HP) reduzidos pelas **Denúncias** válidas.
_Avoid_: Boss (como termo canônico de domínio no backend)

**Inspetor**:
Usuário autorizado a consultar **Denúncias** no mapa de fiscalização, inspecionar seus detalhes e marcar focos validados como **Limpa**.
_Avoid_: Fiscal

**Administrador**:
Usuário autorizado a consultar a visão geral de métricas da plataforma e gerenciar papéis de acesso, promovendo ou rebaixando **Inspetores**.
_Avoid_: Superusuário, moderador

**Limpa**:
Estado de uma **Denúncia** previamente validada cuja remoção do foco de lixo em campo foi confirmada por um **Inspetor**, preservando o histórico e o dano já aplicado ao **Inimigo**.
_Avoid_: Resolvida
