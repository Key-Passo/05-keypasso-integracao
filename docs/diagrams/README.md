# Arquitetura e fluxo de navegação

```mermaid
flowchart TD
    A[Principal] --> B[Configuração do MySQL]
    B --> C[Inicialização do banco]
    C --> D[Tela de Login]
    D -->|Autenticação válida| E[Tela de Seleção]
    E --> F[Agenda de Contatos]
    E --> G[Agenda de Anotações]
    F -->|Voltar| E
    G -->|Voltar| E
    E -->|Sair| D
    F --> H[(MySQL)]
    G --> H
    D --> H
```
