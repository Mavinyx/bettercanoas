# 0002. Autenticação com Access Token curto e Refresh Token rotativo em cookie HttpOnly

- **Status:** accepted

Emitir apenas um JWT de 2 horas obrigava o **Usuário** a refazer login continuamente mesmo estando ativo na plataforma, enquanto estender a validade de um único JWT aumentaria a janela de exposição em caso de vazamento sem possibilidade de revogação. Decidimos separar a autenticação em dois tokens: um **Access Token** JWT stateless com validade de **15 minutos** e um **Refresh Token** opaco de longa duração (**30 dias de inatividade com renovação deslizante, sem teto absoluto**), trafegado exclusivamente em cookie `HttpOnly` (`Path=/api/v1/auth`) e persistido apenas como hash SHA-256 na tabela `refresh_token` com suporte a múltiplas **Sessões** por usuário (`familia_id`).

## Considered Options

- **Manter apenas um JWT com validade longa (ex.: 7 ou 30 dias)**: simples, mas impede revogação individual por dispositivo ou "sair de todos os dispositivos" e amplia a exposição se o token vazar.
- **Refresh Token armazenado apenas no banco (sem envio ao cliente)**: sem um segredo próprio enviado ao cliente, a renovação dependeria apenas do JWT expirado ou do identificador do usuário, permitindo que um Access Token de 15 min roubado fosse renovado indefinidamente.
- **Refresh Token não rotativo ou com teto absoluto de 90 dias**: reutilizar o mesmo segredo por tempo indeterminado dificulta detectar vazamento de cookie; impor teto absoluto forçaria reautenticação periódica mesmo em dispositivos pessoais de uso frequente.
- **Expor Refresh Token no corpo JSON**: facilita clientes sem suporte a cookies, mas expõe o segredo de longa duração ao JavaScript do browser (risco de XSS).

## Consequences

- **Rotação com detecção de reuso e tolerância a corrida entre abas**: cada chamada a `POST /api/v1/auth/refresh` consome o Refresh Token atual (`usado_em`) e emite um novo na mesma `familia_id`. O frontend serializa renovações via `navigator.locks` + fila *single-flight* no interceptador `401` de `apiFetch`, e o backend aplica uma janela de tolerância de **10 segundos** após a rotação antes de considerar um reenvio como comprometimento e revogar toda a família.
- **Escopo de revogação e janela residual de 15 min**: `POST /api/v1/auth/logout` revoga a família atual e limpa os cookies; `POST /api/v1/auth/logout-all` revoga todas as famílias ativas do usuário. Como o `SecurityFilter` valida o Access Token sem consultar a tabela `refresh_token` a cada requisição, um Access Token já emitido permanece válido por no máximo 15 minutos após o logout.
- **Alinhamento de schema e limpeza periódica**: o schema (`database/init/01-schema.sql`) e o modelo relacional (`docs/modeloBanco.erd`) passam a incluir a tabela `refresh_token` com índices por `token_hash`, `usuario_id` e `familia_id`, além de uma rotina agendada no backend para remover registros expirados ou revogados antigos.
