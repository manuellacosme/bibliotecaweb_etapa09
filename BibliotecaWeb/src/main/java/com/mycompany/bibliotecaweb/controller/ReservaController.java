package com.mycompany.bibliotecaweb.controller;

import com.mycompany.bibliotecaweb.model.ReservaDTO;
import com.mycompany.bibliotecaweb.service.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/reservas")
@CrossOrigin("*")
public class ReservaController {

    @Autowired
    private ReservaService service;

    @GetMapping
    public List<ReservaDTO> listar() {
        return service.listar();
    }

    @PostMapping(consumes = "application/json")
    public String reservar(@RequestBody ReservaDTO dto) {

        service.reservar(dto.getClienteId(), dto.getLivroId());
        return "Reserva realizada!";
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelar(@PathVariable int id) {
        try {
            service.cancelar(id);
            return ResponseEntity.ok("Reserva cancelada!");
        } catch (Exception e) { // 👈 pega QUALQUER erro
            e.printStackTrace(); // 👈 mostra no console do NetBeans
            return ResponseEntity.status(500).body("Erro real: " + e.getMessage());
        }
    }

}
