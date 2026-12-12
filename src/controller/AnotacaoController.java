package controller;

import java.util.ArrayList;
import dao.AnotacaoDAO;
import model.Anotacao;

public class AnotacaoController {

    private final AnotacaoDAO dao;

    public AnotacaoController(AnotacaoDAO dao) {
        this.dao = dao;
    }

    public void inserir(Anotacao anotacao) {
        dao.inserir(anotacao);
    }

    public ArrayList<Anotacao> listar() {
        return dao.listar();
    }

    public void atualizar(Anotacao anotacao) {
        dao.atualizar(anotacao);
    }

    public void excluir(int id) {
        dao.excluir(id);
    }

    public ArrayList<Anotacao> buscarPorTitulo(String titulo) {
        return dao.buscarPorTitulo(titulo);
    }
}