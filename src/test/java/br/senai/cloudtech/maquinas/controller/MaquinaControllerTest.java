package br.senai.cloudtech.maquinas.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes automatizados dos endpoints com JUnit 5 e MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
class MaquinaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String MAQUINA_JSON = """
            {
              "nome": "Torno Mecânico 03",
              "tipo": "Torno",
              "setor": "Usinagem",
              "status": "em operação"
            }
            """;

    // a) Página inicial
    @Test
    @DisplayName("GET / deve responder 200 com mensagem de boas-vindas")
    void paginaInicialResponde() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem", notNullValue()));
    }

    // b) Status da aplicação
    @Test
    @DisplayName("GET /status deve retornar aplicação online (HTTP 200)")
    void statusOnline() throws Exception {
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"))
                .andExpect(jsonPath("$.mensagem").value("Aplicação de monitoramento em execução"));
    }

    @Test
    @DisplayName("GET /versao deve retornar a versão da aplicação")
    void versao() throws Exception {
        mockMvc.perform(get("/versao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versao").value("1.0.0"));
    }

    // c) Cadastrar máquina
    @Test
    @DisplayName("POST /maquinas/cadastro deve cadastrar máquina (HTTP 201)")
    void cadastrarMaquina() throws Exception {
        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MAQUINA_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.nome").value("Torno Mecânico 03"))
                .andExpect(jsonPath("$.tipo").value("Torno"))
                .andExpect(jsonPath("$.setor").value("Usinagem"))
                .andExpect(jsonPath("$.status").value("em operação"));
    }

    @Test
    @DisplayName("POST /maquinas/cadastro sem campos obrigatórios deve retornar 400")
    void cadastrarMaquinaInvalida() throws Exception {
        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"\"}"))
                .andExpect(status().isBadRequest());
    }

    // d) Listar máquinas
    @Test
    @DisplayName("GET /maquinas deve retornar a lista de máquinas (HTTP 200)")
    void listarMaquinas() throws Exception {
        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$[0].nome").value("Máquina CNC 01"));
    }

    @Test
    @DisplayName("GET /maquinas/{id} inexistente deve retornar 404")
    void buscarMaquinaInexistente() throws Exception {
        mockMvc.perform(get("/maquinas/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /maquinas/{id} deve atualizar a máquina (HTTP 200)")
    void atualizarMaquina() throws Exception {
        mockMvc.perform(put("/maquinas/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Prensa Hidráulica 02",
                                  "tipo": "Prensa",
                                  "setor": "Estamparia",
                                  "status": "em manutenção"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("em manutenção"));
    }

    @Test
    @DisplayName("DELETE /maquinas/{id} deve remover a máquina (HTTP 204)")
    void removerMaquina() throws Exception {
        String resposta = mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MAQUINA_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = resposta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(delete("/maquinas/" + id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/maquinas/" + id))
                .andExpect(status().isNotFound());
    }

    // e) Registrar dados de produção
    @Test
    @DisplayName("POST /producao deve registrar consumo, horário e peças (HTTP 201)")
    void registrarProducao() throws Exception {
        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "maquinaId": 1,
                                  "consumoKw": 12.5,
                                  "horarioAcionamento": "08:30",
                                  "pecasProduzidas": 150
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.consumoKw").value(12.5))
                .andExpect(jsonPath("$.horarioAcionamento").value("08:30"))
                .andExpect(jsonPath("$.pecasProduzidas").value(150));
    }

    @Test
    @DisplayName("POST /producao para máquina inexistente deve retornar 404")
    void registrarProducaoMaquinaInexistente() throws Exception {
        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "maquinaId": 9999,
                                  "consumoKw": 5.0,
                                  "horarioAcionamento": "10:00",
                                  "pecasProduzidas": 10
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /producao deve listar os dados de produção (HTTP 200)")
    void listarProducao() throws Exception {
        mockMvc.perform(get("/producao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)));
    }

    @Test
    @DisplayName("GET /maquinas/{id}/historico deve retornar histórico de produção e consumo")
    void historicoMaquina() throws Exception {
        mockMvc.perform(get("/maquinas/1/historico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maquina.id").value(1))
                .andExpect(jsonPath("$.consumoTotalKw", notNullValue()))
                .andExpect(jsonPath("$.pecasProduzidasTotal", notNullValue()));
    }
}
