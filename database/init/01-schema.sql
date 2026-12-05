
CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE IF NOT EXISTS bairro
(
  id          INT                          NOT NULL GENERATED ALWAYS AS IDENTITY,
  slug        VARCHAR(100)                 NOT NULL UNIQUE,
  nome        VARCHAR(100)                 NOT NULL,
  codigo_ibge VARCHAR(20)                  UNIQUE,
  poligono    GEOMETRY(MultiPolygon, 4326) NOT NULL,
  regiao_id   INT                         ,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS bairros_proximos
(
  id              INT NOT NULL GENERATED ALWAYS AS IDENTITY,
  bairro_id       INT NOT NULL,
  ponto_coleta_id INT NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS coleta
(
  id             INT NOT NULL GENERATED ALWAYS AS IDENTITY,
  tipo_coleta_id INT NOT NULL,
  semana_id      INT NOT NULL,
  turno_id       INT NOT NULL,
  bairro_id      INT NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS contato
(
  id        INT          NOT NULL GENERATED ALWAYS AS IDENTITY,
  email     VARCHAR(100) UNIQUE,
  telefone  VARCHAR(25)  UNIQUE,
  instagram VARCHAR(30)  UNIQUE,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS denuncia_lixo
(
  id               INT                   NOT NULL GENERATED ALWAYS AS IDENTITY,
  criado_em        TIMESTAMP             NOT NULL DEFAULT CURRENT_TIMESTAMP,
  coordenadas      GEOMETRY(Point, 4326) NOT NULL,
  caminho_imagem   VARCHAR(100)         ,
  severidade       INT                  ,
  justificativa_ia VARCHAR(500)         ,
  categoria        VARCHAR(50)          ,
  endereco         VARCHAR(255)         ,
  dano             INT                  ,
  usuario_id       INT                   NOT NULL,
  inimigo_id       INT                   NOT NULL,
  status_lixo_id   INT                   NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS inimigo
(
  id        INT          NOT NULL GENERATED ALWAYS AS IDENTITY,
  nome      VARCHAR(100) NOT NULL UNIQUE,
  hp_max    INT          NOT NULL DEFAULT 100,
  hp_atual  INT          NOT NULL DEFAULT 100,
  bairro_id INT          NOT NULL,
  status_id INT          NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS material
(
  id          INT          NOT NULL GENERATED ALWAYS AS IDENTITY,
  slug        VARCHAR(100) NOT NULL UNIQUE,
  nome        VARCHAR(100) NOT NULL,
  origem      VARCHAR(100) NOT NULL,
  composicao  VARCHAR(100) NOT NULL,
  url_imagem  VARCHAR(150),
  orientacao  TEXT         NOT NULL,
  cor_lixeira VARCHAR(50)  NOT NULL,
  cor_hex     CHAR(7)      NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS material_palavra
(
  id               INT NOT NULL GENERATED ALWAYS AS IDENTITY,
  palavra_chave_id INT NOT NULL,
  material_id      INT NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS material_ponto
(
  id              INT NOT NULL GENERATED ALWAYS AS IDENTITY,
  ponto_coleta_id INT NOT NULL,
  material_id     INT NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS palavra_chave
(
  id   INT          NOT NULL GENERATED ALWAYS AS IDENTITY,
  nome VARCHAR(100) NOT NULL UNIQUE,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS papel
(
  id   INT          NOT NULL GENERATED ALWAYS AS IDENTITY,
  nome VARCHAR(100) NOT NULL UNIQUE,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS papel_usuario
(
  id         INT NOT NULL GENERATED ALWAYS AS IDENTITY,
  papel_id   INT NOT NULL,
  usuario_id INT NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS ponto_coleta
(
  id          INT                   NOT NULL GENERATED ALWAYS AS IDENTITY,
  slug        VARCHAR(100)          NOT NULL UNIQUE,
  nome        VARCHAR(100)          NOT NULL,
  coordenadas GEOMETRY(Point, 4326) NOT NULL,
  url_imagem  VARCHAR(255)          NOT NULL,
  observacoes VARCHAR(300)         ,
  endereco    VARCHAR(255)          NOT NULL,
  horario     VARCHAR(255)          NOT NULL,
  bairro_id   INT                   NOT NULL,
  contato_id  INT                   NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS regiao
(
  id   INT          NOT NULL GENERATED ALWAYS AS IDENTITY,
  nome VARCHAR(150) NOT NULL UNIQUE,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS semana
(
  id    INT         NOT NULL GENERATED ALWAYS AS IDENTITY,
  nome  VARCHAR(10) NOT NULL UNIQUE,
  ordem SMALLINT    NOT NULL UNIQUE,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS status
(
  id   INT          NOT NULL GENERATED ALWAYS AS IDENTITY,
  nome VARCHAR(100) NOT NULL UNIQUE,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS status_lixo
(
  id   INT         NOT NULL GENERATED ALWAYS AS IDENTITY,
  nome VARCHAR(25) NOT NULL UNIQUE,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS tipo_coleta
(
  id   INT         NOT NULL GENERATED ALWAYS AS IDENTITY,
  nome VARCHAR(50) NOT NULL UNIQUE,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS turno
(
  id    INT         NOT NULL GENERATED ALWAYS AS IDENTITY,
  nome  VARCHAR(15) NOT NULL UNIQUE,
  ordem SMALLINT    NOT NULL UNIQUE,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS usuario
(
  id    INT          NOT NULL GENERATED ALWAYS AS IDENTITY,
  login VARCHAR(100) NOT NULL UNIQUE,
  senha VARCHAR(255) NOT NULL,
  nome  VARCHAR(100),
  xp    INT          NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
);

ALTER TABLE denuncia_lixo DROP CONSTRAINT IF EXISTS FK_usuario_TO_denuncia_lixo;
ALTER TABLE denuncia_lixo
  ADD CONSTRAINT FK_usuario_TO_denuncia_lixo
    FOREIGN KEY (usuario_id)
    REFERENCES usuario (id);

ALTER TABLE denuncia_lixo DROP CONSTRAINT IF EXISTS FK_inimigo_TO_denuncia_lixo;
ALTER TABLE denuncia_lixo
  ADD CONSTRAINT FK_inimigo_TO_denuncia_lixo
    FOREIGN KEY (inimigo_id)
    REFERENCES inimigo (id);

ALTER TABLE inimigo DROP CONSTRAINT IF EXISTS FK_bairro_TO_inimigo;
ALTER TABLE inimigo
  ADD CONSTRAINT FK_bairro_TO_inimigo
    FOREIGN KEY (bairro_id)
    REFERENCES bairro (id);

ALTER TABLE inimigo DROP CONSTRAINT IF EXISTS FK_status_TO_inimigo;
ALTER TABLE inimigo
  ADD CONSTRAINT FK_status_TO_inimigo
    FOREIGN KEY (status_id)
    REFERENCES status (id);

ALTER TABLE denuncia_lixo DROP CONSTRAINT IF EXISTS FK_status_lixo_TO_denuncia_lixo;
ALTER TABLE denuncia_lixo
  ADD CONSTRAINT FK_status_lixo_TO_denuncia_lixo
    FOREIGN KEY (status_lixo_id)
    REFERENCES status_lixo (id);

ALTER TABLE papel_usuario DROP CONSTRAINT IF EXISTS FK_papel_TO_papel_usuario;
ALTER TABLE papel_usuario
  ADD CONSTRAINT FK_papel_TO_papel_usuario
    FOREIGN KEY (papel_id)
    REFERENCES papel (id);

ALTER TABLE papel_usuario DROP CONSTRAINT IF EXISTS FK_usuario_TO_papel_usuario;
ALTER TABLE papel_usuario
  ADD CONSTRAINT FK_usuario_TO_papel_usuario
    FOREIGN KEY (usuario_id)
    REFERENCES usuario (id);

ALTER TABLE bairro DROP CONSTRAINT IF EXISTS FK_regiao_TO_bairro;
ALTER TABLE bairro
  ADD CONSTRAINT FK_regiao_TO_bairro
    FOREIGN KEY (regiao_id)
    REFERENCES regiao (id);

ALTER TABLE coleta DROP CONSTRAINT IF EXISTS FK_tipo_coleta_TO_coleta;
ALTER TABLE coleta
  ADD CONSTRAINT FK_tipo_coleta_TO_coleta
    FOREIGN KEY (tipo_coleta_id)
    REFERENCES tipo_coleta (id);

ALTER TABLE coleta DROP CONSTRAINT IF EXISTS FK_semana_TO_coleta;
ALTER TABLE coleta
  ADD CONSTRAINT FK_semana_TO_coleta
    FOREIGN KEY (semana_id)
    REFERENCES semana (id);

ALTER TABLE coleta DROP CONSTRAINT IF EXISTS FK_turno_TO_coleta;
ALTER TABLE coleta
  ADD CONSTRAINT FK_turno_TO_coleta
    FOREIGN KEY (turno_id)
    REFERENCES turno (id);

ALTER TABLE coleta DROP CONSTRAINT IF EXISTS FK_bairro_TO_coleta;
ALTER TABLE coleta
  ADD CONSTRAINT FK_bairro_TO_coleta
    FOREIGN KEY (bairro_id)
    REFERENCES bairro (id);

ALTER TABLE bairros_proximos DROP CONSTRAINT IF EXISTS FK_bairro_TO_bairros_proximos;
ALTER TABLE bairros_proximos
  ADD CONSTRAINT FK_bairro_TO_bairros_proximos
    FOREIGN KEY (bairro_id)
    REFERENCES bairro (id);

ALTER TABLE bairros_proximos DROP CONSTRAINT IF EXISTS FK_ponto_coleta_TO_bairros_proximos;
ALTER TABLE bairros_proximos
  ADD CONSTRAINT FK_ponto_coleta_TO_bairros_proximos
    FOREIGN KEY (ponto_coleta_id)
    REFERENCES ponto_coleta (id);

ALTER TABLE material_ponto DROP CONSTRAINT IF EXISTS FK_ponto_coleta_TO_material_ponto;
ALTER TABLE material_ponto
  ADD CONSTRAINT FK_ponto_coleta_TO_material_ponto
    FOREIGN KEY (ponto_coleta_id)
    REFERENCES ponto_coleta (id);

ALTER TABLE material_ponto DROP CONSTRAINT IF EXISTS FK_material_TO_material_ponto;
ALTER TABLE material_ponto
  ADD CONSTRAINT FK_material_TO_material_ponto
    FOREIGN KEY (material_id)
    REFERENCES material (id);

ALTER TABLE material_palavra DROP CONSTRAINT IF EXISTS FK_palavra_chave_TO_material_palavra;
ALTER TABLE material_palavra
  ADD CONSTRAINT FK_palavra_chave_TO_material_palavra
    FOREIGN KEY (palavra_chave_id)
    REFERENCES palavra_chave (id);

ALTER TABLE material_palavra DROP CONSTRAINT IF EXISTS FK_material_TO_material_palavra;
ALTER TABLE material_palavra
  ADD CONSTRAINT FK_material_TO_material_palavra
    FOREIGN KEY (material_id)
    REFERENCES material (id);

ALTER TABLE ponto_coleta DROP CONSTRAINT IF EXISTS FK_bairro_TO_ponto_coleta;
ALTER TABLE ponto_coleta
  ADD CONSTRAINT FK_bairro_TO_ponto_coleta
    FOREIGN KEY (bairro_id)
    REFERENCES bairro (id);

ALTER TABLE ponto_coleta DROP CONSTRAINT IF EXISTS FK_contato_TO_ponto_coleta;
ALTER TABLE ponto_coleta
  ADD CONSTRAINT FK_contato_TO_ponto_coleta
    FOREIGN KEY (contato_id)
    REFERENCES contato (id);

ALTER TABLE bairros_proximos ADD CONSTRAINT UQ_bairros_proximos UNIQUE (bairro_id, ponto_coleta_id);
ALTER TABLE coleta ADD CONSTRAINT UQ_coleta UNIQUE (tipo_coleta_id, semana_id, turno_id, bairro_id);
ALTER TABLE material_palavra ADD CONSTRAINT UQ_material_palavra UNIQUE (palavra_chave_id, material_id);
ALTER TABLE material_ponto ADD CONSTRAINT UQ_material_ponto UNIQUE (ponto_coleta_id, material_id);
ALTER TABLE papel_usuario ADD CONSTRAINT UQ_papel_usuario UNIQUE (papel_id, usuario_id);
CREATE INDEX IF NOT EXISTS idx_bairro_poligono ON bairro USING GIST (poligono);
CREATE INDEX IF NOT EXISTS idx_ponto_coleta_coordenadas ON ponto_coleta USING GIST (coordenadas);
CREATE INDEX IF NOT EXISTS idx_denuncia_lixo_coordenadas ON denuncia_lixo USING GIST (coordenadas);
