package config;

public class ConfiguracaoInicial {

    private String endereco;
    private int porta;
    private String usuario;
    private String senha;
    
public ConfiguracaoInicial(String endereco, int porta,
            String usuario, String senha) {

    this.endereco = endereco;
    this.porta = porta;
    this.usuario = usuario;
    this.senha = senha;
    
	}

public String getEndereco() {
    return endereco;
}

public int getPorta() {
    return porta;
}

public String getUsuario() {
    return usuario;
}

public String getSenha() {
    return senha;
}
}