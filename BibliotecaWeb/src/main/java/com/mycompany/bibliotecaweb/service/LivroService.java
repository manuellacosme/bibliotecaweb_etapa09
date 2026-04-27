package com.mycompany.bibliotecaweb.service;

import com.mycompany.bibliotecaweb.model.Livro;
import com.mycompany.bibliotecaweb.repository.LivroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LivroService {

    @Autowired
    private LivroRepository repository;

    public void cadastrarLivro(Livro livro) {
        validarLivro(livro);
        repository.salvar(livro);
    }

    public List<Livro> listarLivros() {
        return repository.listarTodos();
    }

    public void atualizarLivro(Livro livro) {
        validarLivro(livro);
        repository.atualizar(livro);
    }

    public void deletarLivro(int id) {
        repository.deletar(id);
    }

    public void validarLivro(Livro livro) {

        if (livro.getTitulo() == null || livro.getTitulo().isEmpty()) {
            throw new IllegalArgumentException("Título obrigatório");
        }

        if (livro.getQuantidade() < 0) {
            throw new IllegalArgumentException("Quantidade inválida");
        }
    }
}