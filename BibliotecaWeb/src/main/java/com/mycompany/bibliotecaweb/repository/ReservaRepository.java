package com.mycompany.bibliotecaweb.repository;

import com.mycompany.bibliotecaweb.util.Conexao;
import com.mycompany.bibliotecaweb.model.ReservaDTO;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ReservaRepository {

    public List<ReservaDTO> listar() {

        List<ReservaDTO> lista = new ArrayList<>();

        String sql = """
            SELECT r.id, c.nome AS cliente, l.titulo AS livro, r.status, r.cliente_id, r.livro_id
            FROM reservas r
            JOIN clientes c ON c.id = r.cliente_id
            JOIN livros l ON l.id = r.livro_id
        """;

        try ( Connection conn = Conexao.conectar();  PreparedStatement stmt = conn.prepareStatement(sql);  ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                ReservaDTO dto = new ReservaDTO();

                dto.setId(rs.getInt("id"));
                dto.setClienteId(rs.getInt("cliente_id"));
                dto.setLivroId(rs.getInt("livro_id"));
                dto.setNomeCliente(rs.getString("cliente"));
                dto.setTituloLivro(rs.getString("livro"));
                dto.setStatus(rs.getString("status"));

                lista.add(dto);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao listar reservas: " + e.getMessage());
        }

        return lista;
    }

    public void salvar(int clienteId, int livroId) {

        String sql = "INSERT INTO reservas (cliente_id, livro_id) VALUES (?, ?)";

        try ( Connection conn = Conexao.conectar();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clienteId);
            stmt.setInt(2, livroId);

            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao salvar reserva: " + e.getMessage());
        }
    }

    public boolean cancelar(int id) {

        String sql = "DELETE FROM reservas WHERE id=?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            int linhasAfetadas = stmt.executeUpdate();

            return linhasAfetadas > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false; 
        }
    }

}
