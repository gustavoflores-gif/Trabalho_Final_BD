import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class conexao {

    public static Connection conectar_banco() {

        String usuario = "aluno08";
        String url = "jdbc:postgresql://projetos.farroupilha.ifrs.edu.br:35015/aluno08?currentSchema=trabalho_final&stringtype=unspecified";
        String senha = "13013gG*";
        Connection con = null;

        try {
            Class.forName("org.postgresql.Driver");
            con = DriverManager.getConnection(url, usuario, senha);

        } catch (ClassNotFoundException ex) {
            System.out.println("Erro ao carregar o driver: " + ex.getMessage());
        } catch (SQLException ex) {
            System.out.println("Erro ao conectar com o banco de dados: " + ex.getMessage());
        }

        return con;
    }
}