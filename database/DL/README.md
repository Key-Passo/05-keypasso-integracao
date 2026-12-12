# Diagrama Lógico — KeyPasso

## USUARIOS

| Atributo | Domínio lógico | Restrição |
|---|---|---|
| id | Inteiro | Chave primária |
| nome | Texto de até 100 caracteres | Obrigatório |
| email | Texto de até 100 caracteres | Único e obrigatório |
| senha | Texto de até 255 caracteres | Obrigatório |
| codigo_recuperacao | Texto de até 6 caracteres | Opcional |
| criado_em | Data e hora | Valor inicial automático |

## CONTATOS

| Atributo | Domínio lógico | Restrição |
|---|---|---|
| id | Inteiro | Chave primária |
| nome | Texto de até 100 caracteres | Obrigatório |
| cel | Texto de até 20 caracteres | Opcional |
| email | Texto de até 100 caracteres | Opcional |

## ANOTACOES

| Atributo | Domínio lógico | Restrição |
|---|---|---|
| id | Inteiro | Chave primária |
| titulo | Texto de até 100 caracteres | Obrigatório |
| texto | Texto longo | Opcional |
| data_criacao | Data e hora | Valor inicial automático |
| categoria | Texto de até 50 caracteres | Padrão: Outros |
| favorito | Booleano | Padrão: falso |

O modelo lógico é independente do SGBD.
Não existem chaves estrangeiras na implementação atual.
