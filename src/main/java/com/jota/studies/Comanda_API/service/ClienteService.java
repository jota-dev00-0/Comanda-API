package com.jota.studies.Comanda_API.service;

import com.jota.studies.Comanda_API.dto.ClienteDTO;
import com.jota.studies.Comanda_API.entity.Cliente;
import com.jota.studies.Comanda_API.exception.ClienteNotFoundException;
import com.jota.studies.Comanda_API.mapper.ClienteMapper;
import com.jota.studies.Comanda_API.repository.ClienteRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ClienteMapper clienteMapper;

    @Transactional
    public ClienteDTO criarCliente(ClienteDTO cliente){
        Cliente client = clienteMapper.toEntity(cliente);
        return clienteMapper.toDTO(clienteRepository.save(client));
    }

    public ClienteDTO buscarClientePorId(long id) {
        return clienteMapper.toDTO(clienteRepository.findById(id).orElseThrow(
                () -> new ClienteNotFoundException("Cliente Não Encontrado com id: " + id) ));
    }

    public List<ClienteDTO> buscarClientes(){
        return clienteMapper.toDTOList(clienteRepository.findAll());
    }
}
