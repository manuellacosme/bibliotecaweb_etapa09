package com.mycompany.bibliotecaweb.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.mycompany.bibliotecaweb.model.Livro;
import com.mycompany.bibliotecaweb.util.Conexao;

import org.springframework.stereotype.Repository;

@Repository
public class LivroRepository {

    public void salvar(Livro livro) {

        String sql = "INSERT INTO livros (titulo, autor, ano, quantidade) VALUES (?, ?, ?, ?)";

        try ( Connection conn = Conexao.conectar();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, livro.getTitulo());
            stmt.setString(2, livro.getAutor());
            stmt.setInt(3, livro.getAno());
            stmt.setInt(4, livro.getQuantidade());

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar livro", e);
        }
    }

    public List<Livro> listarTodos() {

        List<Livro> lista = new ArrayList<>();
        String sql = "SELECT * FROM livros";

        try ( Connection conn = Conexao.conectar();  PreparedStatement stmt = conn.prepareStatement(sql);  ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Livro livro = new Livro();
                livro.setId(rs.getInt("id"));
                livro.setTitulo(rs.getString("titulo"));
                livro.setAutor(rs.getString("autor"));
                livro.setAno(rs.getInt("ano"));
                livro.setQuantidade(rs.getInt("quantidade"));

                lista.add(livro);
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar livros", e);
        }

        return lista;
    }

    public void deletar(int id) {

        String sql = "DELETE FROM livros WHERE id=?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao deletar livro", e);
        }
    }

    public void atualizar(Livro livro) {

        String sql = "UPDATE livros SET titulo=?, autor=?, ano=?, quantidade=? WHERE id=?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, livro.getTitulo());
            stmt.setString(2, livro.getAutor());
            stmt.setInt(3, livro.getAno());
            stmt.setInt(4, livro.getQuantidade());
            stmt.setInt(5, livro.getId());

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar livro", e);
        }
    }

    public int buscarQuantidade(int livroId) {

        String sql = "SELECT quantidade FROM livros WHERE id=?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, livroId);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("quantidade");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

}
