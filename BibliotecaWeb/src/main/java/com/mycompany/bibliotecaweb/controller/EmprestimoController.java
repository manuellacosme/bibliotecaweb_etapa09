package com.mycompany.bibliotecaweb.controller;

import com.mycompany.bibliotecaweb.model.EmprestimoDTO;
import com.mycompany.bibliotecaweb.service.EmprestimoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/emprestimos")
@CrossOrigin("*")
public class EmprestimoController {

    @Autowired
    private EmprestimoService service;

    @GetMapping
    public ResponseEntity<List<EmprestimoDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PostMapping
    public ResponseEntity<?> emprestar(@RequestBody EmprestimoDTO dto) {
        try {
            service.emprestar(dto);
            return ResponseEntity.ok("Empréstimo realizado!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable int id, @RequestBody EmprestimoDTO dto) {
        try {
            service.atualizar(id, dto);
            return ResponseEntity.ok("Empréstimo atualizado!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletar(@PathVariable int id) {
        try {
            service.devolver(id);
            return ResponseEntity.ok("Empréstimo excluído!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/devolver/{id}")
    public ResponseEntity<?> devolver(@PathVariable int id) {
        try {
            service.devolver(id);
            return ResponseEntity.ok("Livro devolvido!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}