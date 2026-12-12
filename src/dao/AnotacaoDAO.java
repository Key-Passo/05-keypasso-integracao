package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;

import config.ConfiguracaoInicial;
import model.Anotacao;
import util.Conexao;

public class AnotacaoDAO {

    private final ConfiguracaoInicial config;

    public AnotacaoDAO(ConfiguracaoInicial config) {
        this.config = config;
    }

    // CADASTRAR

    public void inserir(Anotacao anotacao) {

        String sql = "INSERT INTO anotacoes "
            + "(titulo, texto, categoria, favorito) "
            + "VALUES (?, ?, ?, ?)";

        try (
            Connection conexao = Conexao.conectar(config);
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {

            stmt.setString(1, anotacao.getTitulo());
            stmt.setString(2, anotacao.getTexto());
            stmt.setString(3, anotacao.getCategoria());
            stmt.setBoolean(4, anotacao.isFavorito());

            if (stmt.executeUpdate() == 0) {
                throw new IllegalStateException(
                    "Não foi possível cadastrar a anotação.");
            }

        } catch (SQLException e) {

            throw tratarErro("cadastrar a anotação", e);
        }
    }

    // LISTAR

    public ArrayList<Anotacao> listar() {

        ArrayList<Anotacao> anotacoes = new ArrayList<>();

        String sql = "SELECT * FROM anotacoes";

        try (
            Connection conexao = Conexao.conectar(config);
            PreparedStatement stmt = conexao.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery()
        ) {

            while (resultado.next()) {

                anotacoes.add(mapearAnotacao(resultado));
            }

        } catch (SQLException e) {

            throw tratarErro("listar as anotações", e);
        }

        return anotacoes;
    }

    // ATUALIZAR

    public void atualizar(Anotacao anotacao) {

        String sql = "UPDATE anotacoes SET "
            + "titulo = ?, texto = ?, categoria = ?, "
            + "favorito = ? WHERE id = ?";

        try (
            Connection conexao = Conexao.conectar(config);
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {

            stmt.setString(1, anotacao.getTitulo());
            stmt.setString(2, anotacao.getTexto());
            stmt.setString(3, anotacao.getCategoria());
            stmt.setBoolean(4, anotacao.isFavorito());
            stmt.setInt(5, anotacao.getId());

            int linhas = stmt.executeUpdate();

            if (linhas == 0) {

                throw new IllegalStateException(
                    "Nenhuma anotação foi atualizada.");
            }

        } catch (SQLException e) {

            throw tratarErro("atualizar a anotação", e);
        }
    }

    // EXCLUIR

    public void excluir(int id) {

        String sql = "DELETE FROM anotacoes WHERE id = ?";

        try (
            Connection conexao = Conexao.conectar(config);
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {

            stmt.setInt(1, id);

            int linhas = stmt.executeUpdate();

            if (linhas == 0) {

                throw new IllegalStateException(
                    "Anotação não encontrada.");
            }

        } catch (SQLException e) {

            throw tratarErro("excluir a anotação", e);
        }
    }

    // BUSCAR POR TÍTULO

    public ArrayList<Anotacao> buscarPorTitulo(String titulo) {

        ArrayList<Anotacao> anotacoes = new ArrayList<>();

        String sql = "SELECT * FROM anotacoes WHERE titulo LIKE ?";

        try (
            Connection conexao = Conexao.conectar(config);
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {

            stmt.setString(1, "%" + titulo + "%");

            try (ResultSet resultado = stmt.executeQuery()) {

                while (resultado.next()) {

                    anotacoes.add(mapearAnotacao(resultado));
                }
            }

        } catch (SQLException e) {

            throw tratarErro("buscar as anotações", e);
        }

        return anotacoes;
    }

    // CONVERTER RESULTADO DO BANCO EM OBJETO

    private Anotacao mapearAnotacao(ResultSet resultado)
        throws SQLException {

        Timestamp data = resultado.getTimestamp("data_criacao");

        return new Anotacao(

            resultado.getInt("id"),
            resultado.getString("titulo"),
            resultado.getString("texto"),
            data == null ? null : data.toLocalDateTime(),
            resultado.getString("categoria"),
            resultado.getBoolean("favorito")
        );
    }

    // TRATAMENTO DE ERROS DO BANCO

    private IllegalStateException tratarErro(
        String operacao, SQLException e) {

        String estado = e.getSQLState();

        String mensagem;

        if (estado != null && estado.startsWith("08")) {

            mensagem = "Não foi possível estabelecer "
                + "comunicação com o MySQL.";

        } else if (estado != null && estado.startsWith("28")) {

            mensagem = "Acesso negado ao banco de dados. "
                + "Verifique suas credenciais.";

        } else if (estado != null && estado.startsWith("23")) {

            mensagem = "A operação viola uma restrição "
                + "do banco de dados.";

        } else {

            mensagem = "Ocorreu um erro ao " + operacao + ".";
        }

        return new IllegalStateException(mensagem, e);
    }
}