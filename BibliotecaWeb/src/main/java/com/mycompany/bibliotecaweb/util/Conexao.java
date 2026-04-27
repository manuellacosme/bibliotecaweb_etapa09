package com.mycompany.bibliotecaweb.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class Conexao {

    private static final String URL = "jdbc:mysql://localhost:3306/BancodeDados_SistemaBiblioteca";
    private static final String USER = "root";
    private static final String PASS = "MOC;1993";

    public static Connection conectar() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            throw new RuntimeException("Erro na conexão", e);
        }
    }
}

