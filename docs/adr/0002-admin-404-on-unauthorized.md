# 0002. Retornar 404 para acessos não autorizados ao painel administrativo

- **Status:** accepted

Por padrão, aplicações Spring Security retornam `401 Unauthorized` ou `403 Forbidden` em endpoints protegidos, e o frontend redireciona usuários não autorizados para `/login` ou `/`. Decidimos que qualquer acesso às rotas administrativas (`/api/v1/admin/**` na API e `/admin` / `/admin/usuarios` no frontend) por usuários não autenticados ou sem `ROLE_ADMIN` deve retornar `404 Not Found` (e renderizar a página `NotFoundPage` no frontend), evitando revelar a existência da área administrativa para usuários comuns ou crawlers.

## Considered Options

- **Padrão HTTP (`401`/`403` na API e redirect no frontend)**: expõe explicitamente que as rotas administrativas existem e estão protegidas.
- **Ocultação com `404 Not Found` na API e `NotFoundPage` no frontend**: reduz a superfície de descoberta das rotas de administração ao custo de exigir tratamento dedicado no `SecurityConfigurations` (para `/api/v1/admin/**`) e no roteamento do frontend.
