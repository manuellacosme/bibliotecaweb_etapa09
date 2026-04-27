package com.mycompany.bibliotecaweb.controller;

import com.mycompany.bibliotecaweb.model.Cliente;
import com.mycompany.bibliotecaweb.repository.ClienteRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RestController
@RequestMapping("/clientes")
@CrossOrigin("*")
public class ClienteController {

    @Autowired
    private ClienteRepository repository;

    @PostMapping
    public String cadastrar(@RequestBody Cliente cliente) {
        repository.salvar(cliente);
        return "Cliente cadastrado com sucesso!";
    }

    @GetMapping
    public List<Cliente> listar() {
        return repository.listarTodos();
    }

    @PutMapping("/{id}")
    public String atualizar(@PathVariable int id, @RequestBody Cliente cliente) {
        cliente.setId(id);
        repository.atualizar(cliente);
        return "Cliente atualizado com sucesso!";
    }

    @DeleteMapping("/{id}")
    public String deletar(@PathVariable int id) {
        repository.deletar(id);
        return "Cliente deletado com sucesso!";
    }
}
