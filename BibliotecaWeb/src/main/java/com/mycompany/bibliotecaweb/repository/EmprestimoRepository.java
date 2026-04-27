package com.mycompany.bibliotecaweb.repository;

import com.mycompany.bibliotecaweb.model.EmprestimoDTO;
import com.mycompany.bibliotecaweb.util.Conexao;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class EmprestimoRepository {

    public List<EmprestimoDTO> listar() {

        List<EmprestimoDTO> lista = new ArrayList<>();

        String sql = """
        SELECT 
            e.id,
            c.nome AS cliente,
            l.titulo AS livro,
            e.data_emprestimo,
            e.data_devolucao,
            e.status
        FROM emprestimos e
        JOIN clientes c ON c.id = e.cliente_id
        JOIN livros l ON l.id = e.livro_id
        """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                EmprestimoDTO e = new EmprestimoDTO();
                e.setId(rs.getInt("id"));
                e.setNomeCliente(rs.getString("cliente"));
                e.setTituloLivro(rs.getString("livro"));

                e.setDataEmprestimo(rs.getDate("data_emprestimo").toLocalDate());
                e.setDataDevolucao(rs.getDate("data_devolucao").toLocalDate());

                e.setStatus(rs.getString("status"));
                lista.add(e);
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar empréstimos: " + e.getMessage());
        }

        return lista;
    }

    public void salvar(EmprestimoDTO dto) {

        String sql = "INSERT INTO emprestimos (cliente_id, livro_id, data_emprestimo, data_devolucao, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            LocalDate hoje = LocalDate.now();
            LocalDate devolucao = hoje.plusDays(15);

            stmt.setInt(1, dto.getClienteId());
            stmt.setInt(2, dto.getLivroId());
            stmt.setDate(3, Date.valueOf(hoje));
            stmt.setDate(4, Date.valueOf(devolucao));
            stmt.setString(5, "EM ABERTO");

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar empréstimo: " + e.getMessage());
        }
    }

    public boolean devolver(int id) {

        String sql = "UPDATE emprestimos SET status='DEVOLVIDO' WHERE id=? AND status='EM ABERTO'";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            throw new RuntimeException("Erro ao devolver: " + e.getMessage());
        }
    }

    public void atualizar(int id, EmprestimoDTO dto) {

        String sql = "UPDATE emprestimos SET cliente_id=?, livro_id=? WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, dto.getClienteId());
            stmt.setInt(2, dto.getLivroId());
            stmt.setInt(3, id);

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar: " + e.getMessage());
        }
    }

    public int contarEmprestimosAtivos(int livroId) {

        String sql = "SELECT COUNT(*) FROM emprestimos WHERE livro_id=? AND status='EM ABERTO'";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, livroId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao contar empréstimos: " + e.getMessage());
        }

        return 0;
    }
}