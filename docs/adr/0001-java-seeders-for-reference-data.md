# 0001. Seeders Java idempotentes para dados de referência

- **Status:** accepted

Os scripts SQL em `database/init/` são executados pelo Docker apenas na criação inicial do volume do PostgreSQL e não facilitam o parsing de GeoJSON/JSON com geometrias PostGIS. Decidimos manter apenas o schema (`01-schema.sql`) e os dados mínimos de bootstrap (`02-seed.sql`) em SQL, delegando a carga idempotente dos dados de referência (`Região`, `Bairro`, `Coleta`, `Material` e `Ponto de Coleta`) a seeders Java executados no startup da aplicação Spring Boot a partir dos arquivos em `backend/src/main/resources/data/`.

## Considered Options

- **Scripts SQL estáticos em `database/init/03-data.sql`**: exigiria pré-processar polígonos GeoJSON em WKT/EWKT manualmente e não rodaria automaticamente sobre volumes `pgdata` já existentes.
- **Seeders Java (`CommandLineRunner`)**: reaproveita `GeoJsonReader` e `ObjectMapper`, garante idempotência via `slug` / `ON CONFLICT DO NOTHING` em qualquer ambiente e mantém os dados em formato legível.
