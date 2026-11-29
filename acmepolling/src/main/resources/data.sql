-- Dados iniciais (baseados no Apendice I do enunciado + casos extras para demonstrar as regras)

INSERT INTO partidos (codigo, nome) VALUES
    (12, 'Partido 12'),
    (23, 'Partido 23');

-- tipo: 1 = Presidente (patrimonio), 2 = Governador (escolaridade)
INSERT INTO candidatos (tipo, numero, nome, codigo_partido, cep, situacao, patrimonio, escolaridade) VALUES
    (1, 12,   'Presidente 12',   12, '00000-00', 'ELEGIVEL',   120000.00, NULL),
    (1, 23,   'Presidente 23',   23, '00000-00', 'ELEGIVEL',   230000.00, NULL),
    (2, 123,  'Governador 12',   12, '11111-11', 'ELEGIVEL',   NULL, 'Graduacao'),
    (2, 234,  'Governador 23',   23, '11111-11', 'ELEGIVEL',   NULL, 'Mestrado'),
    (2, 1212, 'Governador SP 12', 12, '22222-22', 'ELEGIVEL',   NULL, 'Doutorado'),
    (2, 2323, 'Governador SP 23', 23, '22222-22', 'INELEGIVEL', NULL, 'Graduacao');

INSERT INTO votos (id, hora, numero_candidato, cep) VALUES
    -- Apendice I
    (1111, 9,  12,   '00000-00'),
    (2222, 10, 23,   '00000-00'),
    (3333, 11, 23,   '00000-00'),
    (4444, 12, 123,  '11111-11'),
    -- RS: empate 123 x 234 (1 voto valido cada) -> vence 123 (ultimo voto mais cedo: 12h x 13h)
    (5555, 13, 234,  '11111-11'),
    (6666, 18, 123,  '11111-11'),  -- invalido: fora do horario (8h-17h)
    (7777, 10, 123,  '00000-00'),  -- invalido: candidato de outra localidade
    (8888, 9,  999,  '11111-11'),  -- invalido: numero de candidato inexistente
    -- SP
    (9999,  10, 1212, '22222-22'),
    (10000, 11, 2323, '22222-22'), -- invalido: candidato INELEGIVEL
    (10001, 14, 2323, '22222-22'), -- invalido: candidato INELEGIVEL
    (10002, 15, 1212, '22222-22');
