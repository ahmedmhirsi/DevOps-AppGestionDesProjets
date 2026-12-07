package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetDto;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

@RestController
@RequestMapping("/projet")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ProjetController {

    private final IProjetService projetService;

    @PostMapping("/add")
    public Projet addProjet(@RequestBody ProjetDto projetDto) {
        return projetService.addProjet(toEntity(projetDto));
    }

    @PutMapping("/update")
    public Projet updateProjet(@RequestBody ProjetDto projetDto) {
        return projetService.updateProjet(toEntity(projetDto));
    }

    private Projet toEntity(ProjetDto dto) {
        return Projet.builder()
                .id(dto.getId())
                .sujet(dto.getSujet())
                .build();
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjet(@PathVariable Long id) {
        projetService.deleteProjet(id);
    }

    @GetMapping("/get/{id}")
    public Projet getProjetById(@PathVariable Long id) {
        return projetService.getProjetById(id);
    }

    @GetMapping("/all")
    public List<Projet> getAllProjets() {
        return projetService.getAllProjets();
    }
}
