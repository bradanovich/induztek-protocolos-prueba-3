package com.induztek.oficina.service;

import com.induztek.oficina.model.Protocolo;
import com.induztek.oficina.repository.ProtocoloRepository;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class ProtocoloService {

    private final ProtocoloRepository repositorio;

    public ProtocoloService(ProtocoloRepository repositorio) {
        this.repositorio = repositorio;
    }

    // El servicio recibe el protocolo y le pide al repositorio que lo guarde.
    public void guardar(Protocolo protocolo) {
        repositorio.guardar(protocolo);
    }

    public Optional<Protocolo> buscarPorId(String id) {
    return repositorio.buscarPorId(id);
    }
}