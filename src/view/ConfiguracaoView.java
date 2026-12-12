package view;

import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

import config.ConfiguracaoInicial;
import util.Conexao;

public class ConfiguracaoView {

    public ConfiguracaoInicial solicitarConfiguracao()
        throws SQLException {

        String senha = System.getenv("MYSQL_PASSWORD");

        if (senha == null) {
            senha = "";
        }

        ConfiguracaoInicial config =
            new ConfiguracaoInicial(
                "localhost", 3306, "root", senha
            );

        try {

            verificarConexao(config);

            return config;

        } catch (SQLException e) {

            String estado = e.getSQLState();

            if (e.getErrorCode() != 1045 &&
                (estado == null || !estado.startsWith("28"))) {
                throw e;
            }
        }

        // Solicitar senha somente se necessário

        JPasswordField campo = new JPasswordField();

        int resposta = JOptionPane.showConfirmDialog(
            null,
            campo,
            "Informe a senha do MySQL",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (resposta != JOptionPane.OK_OPTION) {
            return null;
        }

        config = new ConfiguracaoInicial(
            "localhost",
            3306,
            "root",
            new String(campo.getPassword())
        );

        verificarConexao(config);

        return config;
    }

    private void verificarConexao(ConfiguracaoInicial config)
        throws SQLException {

        try (Connection conexao =
            Conexao.conectarServidor(config)) {

            String versao = conexao.getMetaData()
                .getDatabaseProductVersion();

            System.out.println("MySQL conectado!");
            System.out.println("Versão do MySQL: " + versao);
        }
    }

    public boolean confirmarCriacaoBanco() {

        return JOptionPane.showConfirmDialog(
            null,
            "O banco keypasso não existe. Deseja criá-lo?",
            "Criação do banco",
            JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION;
    }

    public boolean confirmarCriacaoTabela() {

        return JOptionPane.showConfirmDialog(
            null,
            "A tabela anotacoes não existe. Deseja criá-la?",
            "Criação da tabela",
            JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION;
    }
    public boolean confirmarCriacaoTabelaUsuarios() {

        return JOptionPane.showConfirmDialog(
            null,
            "A tabela usuarios não existe. Deseja criá-la?",
            "Criação da tabela",
            JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION;
    }
    public boolean confirmarCriacaoTabelaContatos() {

        int resposta = JOptionPane.showConfirmDialog(
            null,
            "A tabela de contatos não existe.\nDeseja criá-la?",
            "Configuração inicial - KeyPasso",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        return resposta == JOptionPane.YES_OPTION;
    }
}