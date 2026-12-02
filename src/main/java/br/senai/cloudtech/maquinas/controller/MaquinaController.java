package br.senai.cloudtech.maquinas.controller;

import br.senai.cloudtech.maquinas.models.Maquina;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CRUD de máquinas (RF01 e RF03) e histórico básico de produção e consumo.
 */
@RestController
@RequestMapping("/maquinas")
public class MaquinaController {

    private final MonitoramentoService service;

    public MaquinaController(MonitoramentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Maquina> listar() {
        return service.listarMaquinas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Maquina> buscar(@PathVariable Long id) {
        return service.buscarMaquina(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/cadastro")
    public ResponseEntity<Maquina> cadastrar(@Valid @RequestBody Maquina maquina) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvarMaquina(maquina));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Maquina> atualizar(@PathVariable Long id, @Valid @RequestBody Maquina maquina) {
        return service.atualizarMaquina(id, maquina)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        return service.removerMaquina(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/historico")
    public ResponseEntity<Map<String, Object>> historico(@PathVariable Long id) {
        return service.buscarMaquina(id).map(maquina -> {
            List<Producao> registros = service.listarProducoesDaMaquina(id);
            double consumoTotal = registros.stream().mapToDouble(Producao::getConsumoKw).sum();
            int pecasTotal = registros.stream().mapToInt(Producao::getPecasProduzidas).sum();

            Map<String, Object> resposta = new LinkedHashMap<>();
            resposta.put("maquina", maquina);
            resposta.put("totalRegistros", registros.size());
            resposta.put("consumoTotalKw", consumoTotal);
            resposta.put("pecasProduzidasTotal", pecasTotal);
            resposta.put("registros", registros);
            return ResponseEntity.ok(resposta);
        }).orElse(ResponseEntity.notFound().build());
    }
}
