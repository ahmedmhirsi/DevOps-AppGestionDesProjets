package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.EquipeDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

@RestController
@RequestMapping("/equipe")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EquipeController {

    private final IEquipeService equipeService;

    @PostMapping("/add")
    public Equipe addEquipe(@RequestBody EquipeDto equipeDto) {
        return equipeService.addEquipe(toEntity(equipeDto));
    }

    @PutMapping("/update")
    public Equipe updateEquipe(@RequestBody EquipeDto equipeDto) {
        return equipeService.updateEquipe(toEntity(equipeDto));
    }

    private Equipe toEntity(EquipeDto dto) {
        Entreprise entreprise = null;
        if (dto.getEntreprise() != null) {
            entreprise = Entreprise.builder()
                    .id(dto.getEntreprise().getId())
                    .nom(dto.getEntreprise().getNom())
                    .adresse(dto.getEntreprise().getAdresse())
                    .build();
        }
        return Equipe.builder()
                .id(dto.getId())
                .nom(dto.getNom())
                .specialite(dto.getSpecialite())
                .entreprise(entreprise)
                .build();
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public Equipe getEquipeById(@PathVariable Long id) {
        return equipeService.getEquipeById(id);
    }

    @GetMapping("/all")
    public List<Equipe> getAllEquipes() {
        return equipeService.getAllEquipes();
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<Equipe> getEquipesByEntreprise(@PathVariable Long entrepriseId) {
        return equipeService.getEquipesByEntreprise(entrepriseId);
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public Equipe assignEquipeToEntreprise(@PathVariable Long equipeId, @PathVariable Long entrepriseId) {
        return equipeService.assignEquipeToEntreprise(equipeId, entrepriseId);
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public Equipe assignEquipeToProjet(@PathVariable Long equipeId, @PathVariable Long projetId) {
        return equipeService.assignEquipeToProjet(equipeId, projetId);
    }
}
