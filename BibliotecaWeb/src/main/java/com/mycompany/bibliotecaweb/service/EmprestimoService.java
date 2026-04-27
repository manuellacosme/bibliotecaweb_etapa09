package com.mycompany.bibliotecaweb.service;

import com.mycompany.bibliotecaweb.model.EmprestimoDTO;
import com.mycompany.bibliotecaweb.repository.EmprestimoRepository;
import com.mycompany.bibliotecaweb.repository.LivroRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmprestimoService {

    @Autowired
    private EmprestimoRepository repository;

    @Autowired
    private LivroRepository livroRepository;

    public List<EmprestimoDTO> listar() {
        return repository.listar();
    }

    public void emprestar(EmprestimoDTO dto) {

        if (dto.getClienteId() <= 0 || dto.getLivroId() <= 0) {
            throw new IllegalArgumentException("Dados inválidos");
        }

        int quantidadeTotal = livroRepository.buscarQuantidade(dto.getLivroId());
        int emprestimos = repository.contarEmprestimosAtivos(dto.getLivroId());

        int disponivel = quantidadeTotal - emprestimos;

        if (disponivel <= 0) {
            throw new IllegalArgumentException("Não há livros disponíveis para empréstimo");
        }

        repository.salvar(dto);
    }

    public void devolver(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID inválido");
        }

        repository.devolver(id);
    }

    public void atualizar(int id, EmprestimoDTO dto) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID inválido");
        }

        if (dto.getClienteId() <= 0 || dto.getLivroId() <= 0) {
            throw new IllegalArgumentException("Dados inválidos");
        }

        repository.atualizar(id, dto);
    }
}