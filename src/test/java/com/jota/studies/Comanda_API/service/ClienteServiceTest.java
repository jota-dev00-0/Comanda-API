package com.jota.studies.Comanda_API.service;

import com.jota.studies.Comanda_API.dto.ClienteDTO;
import com.jota.studies.Comanda_API.entity.Cliente;
import com.jota.studies.Comanda_API.exception.ClienteNotFoundException;
import com.jota.studies.Comanda_API.mapper.ClienteMapper;
import com.jota.studies.Comanda_API.repository.ClienteRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
public class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @Mock
    private ClienteMapper mapper;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void deveLancarExcecaoQuandoClienteNaoEncontrado(){
        Assertions.assertThrows(ClienteNotFoundException.class, () -> {
            clienteService.buscarClientePorId(1L);
        });
    }

    @Test
    void deveCriarClienteComSucesso(){
        ClienteDTO dtoInicial = new ClienteDTO();
        dtoInicial.setNome("J");
        Cliente cliente = new Cliente();

        Mockito.when(mapper.toEntity(dtoInicial)).thenReturn(cliente);
        Mockito.when(repository.save(cliente)).thenReturn(cliente);
        Mockito.when(mapper.toDTO(cliente)).thenReturn(dtoInicial);

        ClienteDTO resultado = clienteService.criarCliente(dtoInicial);

        Assertions.assertEquals(dtoInicial.getNome(), resultado.getNome());
    }

}
