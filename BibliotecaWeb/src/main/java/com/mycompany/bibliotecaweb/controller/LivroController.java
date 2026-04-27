package com.mycompany.bibliotecaweb.controller;

import com.mycompany.bibliotecaweb.model.Livro;
import org.springframework.web.bind.annotation.*;
import com.mycompany.bibliotecaweb.service.LivroService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RestController
@RequestMapping("/livros")
@CrossOrigin("*")
public class LivroController {

    @Autowired
    private LivroService service;

    @PostMapping
    public String cadastrarLivro(@RequestBody Livro livro) {
        service.cadastrarLivro(livro);
        return "Livro cadastrado com sucesso!";
    }

    @GetMapping
    public List<Livro> listarLivros() {
        return service.listarLivros();
    }

    @PutMapping("/{id}")
    public String atualizarLivro(@PathVariable int id, @RequestBody Livro livro) {

        livro.setId(id);
        service.atualizarLivro(livro);

        return "Livro atualizado com sucesso!";
    }

    @DeleteMapping("/{id}")
    public String deletarLivro(@PathVariable int id) {
        service.deletarLivro(id);
        return "Livro deletado com sucesso!";
    }
}
