-- Criação da tabela de tipos de pão
CREATE TABLE IF NOT EXISTS pao (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identificador único do tipo de pão',
    nome VARCHAR(100) NOT NULL COMMENT 'Nome do tipo de pão (ex: Pão Francês)',
    descricao TEXT COMMENT 'Descrição detalhada do pão',
    tempo_preparo INT NOT NULL COMMENT 'Tempo de preparo em minutos',
    cor VARCHAR(7) DEFAULT '#4CAF50' COMMENT 'Cor para identificação visual (formato hex)',
    ativo BOOLEAN DEFAULT TRUE COMMENT 'Indica se o tipo de pão está ativo',
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Data e hora de criação do registro',
    data_atualizacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Data e hora da última atualização',

    -- Índices para melhorar performance das consultas
    INDEX idx_nome (nome),
    INDEX idx_ativo (ativo),
    INDEX idx_tempo_preparo (tempo_preparo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
  COMMENT='Tabela que armazena os tipos de pão oferecidos pela padaria';

-- Criação da tabela de fornadas
CREATE TABLE IF NOT EXISTS fornada (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identificador único da fornada',
    pao_id BIGINT NOT NULL COMMENT 'Referência ao tipo de pão (FK)',
    data_inicio TIMESTAMP NOT NULL COMMENT 'Momento em que o pão foi colocado no forno',
    data_previsao_fim TIMESTAMP NOT NULL COMMENT 'Previsão de quando o pão estará pronto',
    status ENUM('EM_PREPARO', 'PRONTO', 'RETIRADO') DEFAULT 'EM_PREPARO' COMMENT 'Status atual da fornada',
    quantidade INT DEFAULT 1 COMMENT 'Quantidade de unidades na fornada',
    observacoes TEXT COMMENT 'Observações sobre a fornada (ex: extra crocante)',
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Data e hora de criação do registro',

    -- Chave estrangeira para garantir integridade referencial
    FOREIGN KEY (pao_id) REFERENCES pao(id) ON DELETE CASCADE ON UPDATE CASCADE,

    -- Índices para melhorar performance das consultas
    INDEX idx_data_inicio (data_inicio),
    INDEX idx_status (status),
    INDEX idx_pao_id (pao_id),
    INDEX idx_data_previsao (data_previsao_fim),
    INDEX idx_status_data_inicio (status, data_inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
  COMMENT='Tabela que armazena as fornadas de pão';

-- Inserção de dados iniciais para demonstração e teste
INSERT IGNORE INTO pao (nome, descricao, tempo_preparo, cor) VALUES 
('Pão Francês', 'Pãozinho tradicional brasileiro, crocante por fora e macio por dentro', 25, '#D2691E'),
('Pão Doce', 'Pão doce macio e levemente adocicado, perfeito para o lanche da tarde', 30, '#FFB6C1'),
('Pão de Açúcar', 'Pão doce coberto com açúcar cristal, uma delícia para as crianças', 35, '#FFF8DC'),
('Pão Integral', 'Pão saudável feito com farinha integral, rico em fibras', 40, '#8B4513'),
('Pão de Leite', 'Pão macio e nutritivo feito com leite fresco, ideal para sanduíches', 28, '#F5F5DC'),
('Bisnaguinha', 'Pãozinho pequeno e macio, perfeito para lanches rápidos', 20, '#FFFFE0'),
('Pão de Centeio', 'Pão escuro com sabor marcante, feito com farinha de centeio', 45, '#A0522D'),
('Pão Australiano', 'Pão doce com cobertura crocante e recheio cremoso', 50, '#DEB887');

-- Mensagem de confirmação
SELECT 'Banco de dados PãoKentin criado com sucesso!' as mensagem;
