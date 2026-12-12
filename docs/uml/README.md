# Diagrama de Classes — KeyPasso

```mermaid
classDiagram
    class Principal
    class ConfiguracaoInicial
    class ConfiguracaoView
    class InicializadorBanco
    class Conexao

    class Usuario
    class AuthController
    class EmailUtils
    class TelaLogin
    class TelaCadastro
    class TelaEsqueceuSenha
    class TelaRedefinirSenha
    class TelaPrincipal

    class Contato
    class ContatoDAO
    class AgendaController
    class ContatoView

    class Anotacao
    class AnotacaoDAO
    class AnotacaoController
    class AnotacaoView

    Principal ..> ConfiguracaoView
    Principal ..> InicializadorBanco
    Principal ..> Conexao
    Principal ..> TelaLogin

    Conexao ..> ConfiguracaoInicial
    InicializadorBanco ..> Conexao

    TelaLogin ..> AuthController
    TelaCadastro ..> AuthController
    TelaEsqueceuSenha ..> AuthController
    TelaRedefinirSenha ..> AuthController
    AuthController ..> Usuario
    AuthController ..> Conexao
    AuthController ..> EmailUtils

    TelaLogin ..> TelaPrincipal
    TelaPrincipal ..> ContatoView
    TelaPrincipal ..> AnotacaoView

    ContatoView --> AgendaController
    AgendaController --> ContatoDAO
    ContatoDAO ..> Contato
    ContatoDAO ..> Conexao

    AnotacaoView --> AnotacaoController
    AnotacaoController --> AnotacaoDAO
    AnotacaoDAO ..> Anotacao
    AnotacaoDAO ..> Conexao
```

Visão geral das principais classes e dependências do sistema integrado.

A arquitetura separa as interfaces gráficas, os controladores,
os modelos, a persistência e a configuração do banco de dados.
