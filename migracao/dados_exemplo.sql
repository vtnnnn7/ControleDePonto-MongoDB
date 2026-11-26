-- Dados FICTICIOS para testar a migracao (CPFs inventados).
USE controle_ponto;

INSERT INTO funcionario (id, nome, cpf, cargo, salario) VALUES
 (1, 'Maria Souza',   '111.111.111-11', 'Analista',     4500.00),
 (2, 'Joao Pereira',  '222.222.222-22', 'Motorista',    2800.50),
 (3, 'Ana Lima',      '333.333.333-33', 'Supervisora',  6200.00);

INSERT INTO registro_ponto (id, funcionario_id, data_hora, tipo) VALUES
 (1, 1, '2026-11-03 08:00:00', 'ENTRADA'),
 (2, 1, '2026-11-03 17:05:00', 'SAIDA'),
 (3, 2, '2026-11-03 07:30:00', 'ENTRADA'),
 (4, 2, '2026-11-03 16:40:00', 'SAIDA'),
 (5, 3, '2026-11-04 09:00:00', 'ENTRADA');
