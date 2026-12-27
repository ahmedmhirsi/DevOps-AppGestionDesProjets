package tn.esprit.backend;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void entrepriseEndpointsWorkEndToEnd() throws Exception {
        String resp = mockMvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Esprit\",\"adresse\":\"Tunis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Esprit"))
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(resp, "$.id");

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Esprit"));

        mockMvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + id + ",\"nom\":\"Esprit2\",\"adresse\":\"Ariana\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/entreprise/get/" + id))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/entreprise/delete/" + id))
                .andExpect(status().isOk());
    }

    @Test
    void equipeProjetAndProjetDetailleEndpointsWork() throws Exception {
        String entResp = mockMvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Ent1\",\"adresse\":\"Tunis\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Number entId = JsonPath.read(entResp, "$.id");

        String eqResp = mockMvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"TeamA\",\"specialite\":\"DevOps\",\"entreprise\":{\"id\":" + entId + ",\"nom\":\"Ent1\",\"adresse\":\"Tunis\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("TeamA"))
                .andReturn().getResponse().getContentAsString();
        Number eqId = JsonPath.read(eqResp, "$.id");

        mockMvc.perform(get("/equipe/all")).andExpect(status().isOk());
        mockMvc.perform(get("/equipe/get/" + eqId)).andExpect(status().isOk());
        mockMvc.perform(get("/equipe/by-entreprise/" + entId)).andExpect(status().isOk());
        mockMvc.perform(put("/equipe/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + eqId + ",\"nom\":\"TeamB\",\"specialite\":\"Cloud\"}"))
                .andExpect(status().isOk());

        String projResp = mockMvc.perform(post("/projet/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sujet\":\"K8s\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("K8s"))
                .andReturn().getResponse().getContentAsString();
        Number projId = JsonPath.read(projResp, "$.id");

        mockMvc.perform(get("/projet/all")).andExpect(status().isOk());
        mockMvc.perform(get("/projet/get/" + projId)).andExpect(status().isOk());
        mockMvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + projId + ",\"sujet\":\"K8s-Updated\"}"))
                .andExpect(status().isOk());

        String pdResp = mockMvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Desc\",\"technologie\":\"Docker\",\"coutProvisoire\":500.0,\"dateDebut\":\"2026-12-01\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technologie").value("Docker"))
                .andReturn().getResponse().getContentAsString();
        Number pdId = JsonPath.read(pdResp, "$.id");

        mockMvc.perform(get("/projet-detaille/all")).andExpect(status().isOk());
        mockMvc.perform(get("/projet-detaille/get/" + pdId)).andExpect(status().isOk());
        mockMvc.perform(get("/projet-detaille/by-projet/" + projId)).andExpect(status().isOk());
        mockMvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + pdId + ",\"description\":\"Desc2\",\"technologie\":\"K8s\",\"coutProvisoire\":600.0,\"dateDebut\":\"2026-12-02\"}"))
                .andExpect(status().isOk());
    }
}
