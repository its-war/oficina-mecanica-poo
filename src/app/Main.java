package app;

import controller.SistemaOficina;
import dao.ConexaoBD;
import view.Funcionalidades;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Connection conexao = ConexaoBD.getConnection();
             Scanner scanner = new Scanner(System.in)) {
            SistemaOficina sistema = new SistemaOficina(conexao);
            Funcionalidades funcionalidades = new Funcionalidades(sistema, scanner);
            funcionalidades.iniciar();
        } catch (IllegalStateException erro) {
            System.err.println(erro.getMessage());
            System.exit(1);
        } catch (SQLException erro) {
            System.err.println("Erro no MySQL. Verifique se o servidor está ativo, se o banco existe e se o usuário tem acesso.");
            System.exit(1);
        }
    }
}
