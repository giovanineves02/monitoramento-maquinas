package br.senai.cloudtech.maquinas.controller;

import br.senai.cloudtech.maquinas.models.Producao;
import br.senai.cloudtech.maquinas.service.MonitoramentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Registro e consulta dos dados de produção e consumo (RF02 e RF04).
 */
@RestController
@RequestMapping("/producao")
public class ProducaoController {

    private final MonitoramentoService service;

    public ProducaoController(MonitoramentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Producao> listar() {
        return service.listarProducoes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producao> buscar(@PathVariable Long id) {
        return service.buscarProducao(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Producao> registrar(@Valid @RequestBody Producao producao) {
        return service.registrarProducao(producao)
                .map(p -> ResponseEntity.status(HttpStatus.CREATED).body(p))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producao> atualizar(@PathVariable Long id, @Valid @RequestBody Producao producao) {
        return service.atualizarProducao(id, producao)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        return service.removerProducao(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
