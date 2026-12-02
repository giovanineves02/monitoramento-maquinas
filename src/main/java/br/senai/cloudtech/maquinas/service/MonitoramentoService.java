package br.senai.cloudtech.maquinas.service;

import br.senai.cloudtech.maquinas.models.Maquina;
import br.senai.cloudtech.maquinas.models.Producao;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Camada de serviço com armazenamento em memória das máquinas e dos
 * registros de produção. Os dados são reiniciados quando a aplicação reinicia.
 */
@Service
public class MonitoramentoService {

    private final Map<Long, Maquina> maquinas = new ConcurrentHashMap<>();
    private final Map<Long, Producao> producoes = new ConcurrentHashMap<>();
    private final AtomicLong sequenciaMaquina = new AtomicLong(0);
    private final AtomicLong sequenciaProducao = new AtomicLong(0);

    public MonitoramentoService() {
        // Dados iniciais para demonstração
        Maquina cnc = salvarMaquina(new Maquina(null, "Máquina CNC 01", "CNC", "Usinagem", "em operação"));
        Maquina prensa = salvarMaquina(new Maquina(null, "Prensa Hidráulica 02", "Prensa", "Estamparia", "parada"));
        registrarProducao(new Producao(null, cnc.getId(), 12.5, "08:30", 150));
        registrarProducao(new Producao(null, prensa.getId(), 20.0, "07:00", 80));
    }

    // ----------------------- Máquinas -----------------------

    public List<Maquina> listarMaquinas() {
        List<Maquina> lista = new ArrayList<>(maquinas.values());
        lista.sort(Comparator.comparing(Maquina::getId));
        return lista;
    }

    public Optional<Maquina> buscarMaquina(Long id) {
        return Optional.ofNullable(maquinas.get(id));
    }

    public Maquina salvarMaquina(Maquina maquina) {
        maquina.setId(sequenciaMaquina.incrementAndGet());
        maquinas.put(maquina.getId(), maquina);
        return maquina;
    }

    public Optional<Maquina> atualizarMaquina(Long id, Maquina dados) {
        Maquina existente = maquinas.get(id);
        if (existente == null) {
            return Optional.empty();
        }
        existente.setNome(dados.getNome());
        existente.setTipo(dados.getTipo());
        existente.setSetor(dados.getSetor());
        existente.setStatus(dados.getStatus());
        return Optional.of(existente);
    }

    public boolean removerMaquina(Long id) {
        if (maquinas.remove(id) == null) {
            return false;
        }
        producoes.values().removeIf(p -> p.getMaquinaId().equals(id));
        return true;
    }

    // ----------------------- Produção -----------------------

    public List<Producao> listarProducoes() {
        List<Producao> lista = new ArrayList<>(producoes.values());
        lista.sort(Comparator.comparing(Producao::getId));
        return lista;
    }

    public List<Producao> listarProducoesDaMaquina(Long maquinaId) {
        return listarProducoes().stream()
                .filter(p -> p.getMaquinaId().equals(maquinaId))
                .toList();
    }

    public Optional<Producao> buscarProducao(Long id) {
        return Optional.ofNullable(producoes.get(id));
    }

    /**
     * Registra a produção somente se a máquina existir.
     */
    public Optional<Producao> registrarProducao(Producao producao) {
        if (!maquinas.containsKey(producao.getMaquinaId())) {
            return Optional.empty();
        }
        producao.setId(sequenciaProducao.incrementAndGet());
        producao.setDataRegistro(LocalDateTime.now());
        producoes.put(producao.getId(), producao);
        return Optional.of(producao);
    }

    public Optional<Producao> atualizarProducao(Long id, Producao dados) {
        Producao existente = producoes.get(id);
        if (existente == null || !maquinas.containsKey(dados.getMaquinaId())) {
            return Optional.empty();
        }
        existente.setMaquinaId(dados.getMaquinaId());
        existente.setConsumoKw(dados.getConsumoKw());
        existente.setHorarioAcionamento(dados.getHorarioAcionamento());
        existente.setPecasProduzidas(dados.getPecasProduzidas());
        return Optional.of(existente);
    }

    public boolean removerProducao(Long id) {
        return producoes.remove(id) != null;
    }
}
