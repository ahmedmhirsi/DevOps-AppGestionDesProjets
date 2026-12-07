package tn.esprit.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjetDetailleDto {
    private Long id;
    private String description;
    private String technologie;
    private Double coutProvisoire;
    private LocalDate dateDebut;
    private ProjetDto projet;
}
