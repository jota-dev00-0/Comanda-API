package com.jota.studies.Comanda_API.controller;

import com.jota.studies.Comanda_API.dto.ClienteDTO;
import com.jota.studies.Comanda_API.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @PostMapping
    public ResponseEntity<ClienteDTO> registrarCliente(@RequestBody @Valid ClienteDTO clienteDTO){
        ClienteDTO newCliente = clienteService.criarCliente(clienteDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(newCliente);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDTO> retornarCliente(@PathVariable @Valid Long id){
        ClienteDTO cliente = clienteService.buscarClientePorId(id);
        return ResponseEntity.ok(cliente);
    }

    @GetMapping
    public ResponseEntity<List<ClienteDTO>> listarClientes(){
        List<ClienteDTO> clienteDTOList = clienteService.buscarClientes();
        return ResponseEntity.ok(clienteDTOList);
    }


}
