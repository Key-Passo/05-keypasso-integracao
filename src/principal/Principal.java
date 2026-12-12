package principal;
import util.Conexao;
import java.sql.SQLException;
import view.TelaLogin;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import config.ConfiguracaoInicial;
import config.InicializadorBanco;
import view.ConfiguracaoView;

public class Principal {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> iniciar());
    }

    private static void iniciar() {

        ConfiguracaoView view = new ConfiguracaoView();

        try {

            System.out.println("===== KEYPASSO =====");

            // CONEXÃO COM MYSQL

            ConfiguracaoInicial config =
                view.solicitarConfiguracao();

            if (config == null) {
                return;
                
            }
            Conexao.configurar(config);

            InicializadorBanco inicializador =
                new InicializadorBanco(config);

            // VERIFICAR BANCO DE DADOS

            if (!inicializador.bancoExiste()) {

                boolean autorizacao =
                    view.confirmarCriacaoBanco();

                if (!inicializador.prepararBanco(autorizacao)) {

                    System.out.println(
                        "Inicialização interrompida."
                    );

                    return;
                }
            }

            // VERIFICAR TABELA

            if (!inicializador.tabelaExiste()) {

                boolean autorizacao =
                    view.confirmarCriacaoTabela();

                if (!inicializador.prepararTabela(autorizacao)) {

                    System.out.println(
                        "Inicialização interrompida."
                    );

                    return;
                }
            }
            
         // VERIFICAR TABELA DE USUARIOS

            if (!inicializador.tabelaUsuariosExiste()) {

                boolean autorizacao =
                    view.confirmarCriacaoTabelaUsuarios();

                if (!inicializador.prepararTabelaUsuarios(autorizacao)) {

                    System.out.println(
                        "Inicialização interrompida."
                    );

                    return;
                }
            }

            System.out.println(
                "KeyPasso inicializado com sucesso!"
            );

         // ABRIR TELA DE LOGIN
            
         // VERIFICAR TABELA DE CONTATOS

            if (!inicializador.tabelaContatosExiste()) {

                boolean autorizacao =
                    view.confirmarCriacaoTabelaContatos();

                if (!inicializador.prepararTabelaContatos(autorizacao)) {

                    System.out.println(
                        "Inicialização interrompida."
                    );

                    return;
                }
            }

            TelaLogin telaLogin = new TelaLogin();
            telaLogin.setVisible(true);
            
            
        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                null,
                "Erro na inicialização do KeyPasso:\n"
                    + e.getMessage(),
                "Erro de conexão",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }
}