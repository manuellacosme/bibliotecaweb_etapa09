package com.mycompany.bibliotecaweb.service;

import com.mycompany.bibliotecaweb.repository.ReservaRepository;
import com.mycompany.bibliotecaweb.model.ReservaDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository repository;

    public List<ReservaDTO> listar() {
        return repository.listar();
    }

    public void reservar(int clienteId, int livroId) {

        if (clienteId <= 0) {
            throw new IllegalArgumentException("Cliente inválido");
        }

        if (livroId <= 0) {
            throw new IllegalArgumentException("Livro inválido");
        }

        repository.salvar(clienteId, livroId);
    }

    public void cancelar(int id) {

        if (id <= 0) {
            throw new RuntimeException("ID inválido");
        }

        boolean removido = repository.cancelar(id);

        if (!removido) {
            throw new RuntimeException("Reserva não encontrada ou não pôde ser excluída");
        }
    }

}
