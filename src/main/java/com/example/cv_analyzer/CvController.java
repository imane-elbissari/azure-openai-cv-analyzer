package com.example.cv_analyzer;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/cv")
public class CvController {

    private final CvAnalyzerService service;
    private final CvExtractionService extractionService;

    public CvController(CvAnalyzerService service, CvExtractionService extractionService) {
        this.service = service;
        this.extractionService = extractionService;
    }

    @PostMapping(
            value = "/analyser",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8"
    )
    public ResponseEntity<Map<String, String>> analyserCv(@RequestBody Map<String, String> payload) {
        if (payload == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erreur", "Le corps de la requête JSON est requis."));
        }

        String texteCv = payload.get("cv");
        if (texteCv == null || texteCv.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erreur", "Le champ 'cv' est requis."));
        }

        try {
            String analyse = service.analyserCv(texteCv);
            return ResponseEntity.ok(Map.of("resultat", analyse));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("erreur", "Échec de l'analyse du CV : " + e.getMessage()));
        }
    }

    @PostMapping(
            value = "/analyser-fichier",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8"
    )
    public ResponseEntity<Map<String, String>> analyserCvFichier(@RequestParam("file") MultipartFile file) {
        try {
            String texteExtrait = extractionService.extraireTexte(file);
            if (texteExtrait == null || texteExtrait.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("erreur", "Aucun texte exploitable n'a pu être extrait du fichier."));
            }

            String analyse = service.analyserCv(texteExtrait);
            return ResponseEntity.ok(Map.of("resultat", analyse));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erreur", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("erreur", "Erreur lors de la lecture du fichier : " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("erreur", "Échec de l'analyse du CV : " + e.getMessage()));
        }
    }
}