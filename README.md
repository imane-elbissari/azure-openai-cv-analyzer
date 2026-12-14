# azure-openai-cv-analyzer — Guide de Conception, Déploiement et Fonctionnement

**azure-openai-cv-analyzer** est une application web full-stack développée avec **Java 17**, **Spring Boot** et **Azure OpenAI (`gpt-4o`)**. Elle permet de déposer un curriculum vitae (`.pdf`, `.docx`, `.txt`), d'en extraire automatiquement le contenu textuel et de générer une synthèse claire et structurée en **5 points clés** grâce à l'intelligence artificielle générative.



## 1. Présentation et objectifs

L'analyse manuelle de CV demande du temps et se heurte à la diversité des formats de documents. **azure-openai-cv-analyzer** automatise cette étape en centralisant :

* **La lecture multi-format** des documents (`.pdf`, `.docx`, `.txt`) côté serveur.
* **La compréhension sémantique par LLM** via **Azure OpenAI (`gpt-4o`)** pour extraire l'essentiel d'un profil.
* **Une interface web réactive** intégrée directement dans l'application Spring Boot, sans rechargement complet de la page.
* **Un hébergement Cloud sécurisé** sur **Microsoft Azure App Service**, avec externalisation des secrets via les variables d'environnement.

---

## 2. Architecture du projet

L'application suit une architecture monolithique **Spring Boot** : le backend REST et l'interface statique (`index.html`) sont compilés et empaquetés dans une archive exécutable unique (`cv-analyzer-0.0.1-SNAPSHOT.jar`).

```text
cv-analyzer/
├── .gitignore                          # Exclut target/, *.jar, test.log, .vscode/, etc.
├── .gitattributes                      # Règles de fins de lignes Git
├── README.md                           # Documentation et guide du projet
├── pom.xml                             # Dépendances Maven (Spring Boot, Azure OpenAI, PDFBox, POI)
├── mvnw / mvnw.cmd                     # Maven Wrapper (build reproductible sans installation globale)
├── .mvn/wrapper/
│   └── maven-wrapper.properties
└── src/
    └── main/
        ├── java/com/example/cvanalyzer/
        │   ├── CvAnalyzerApplication.java # Point d'entrée (@SpringBootApplication)
        │   ├── CvController.java          # Endpoint REST POST /api/cv/analyser-fichier
        │   ├── CvExtractionService.java   # Extraction et nettoyage du texte (.pdf, .docx, .txt)
        │   └── CvAnalyzerService.java     # Appel à Azure OpenAI (gpt-4o) et structuration de la réponse
        └── resources/
            ├── application.properties     # Configuration serveur et variables d'environnement
            └── static/
                └── index.html             # Interface utilisateur (HTML, CSS, JS)
