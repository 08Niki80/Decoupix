# Icônes des outils

Images chargées par `src/appli/decoupage/ihm/Icones.java`, utilisées comme curseur de souris
et comme icône sur les boutons d'outils. Une image absente est remplacée par le curseur standard de Java.

| Fichier           | Outil                        | Point actif (endroit qui « clique ») |
|-------------------|------------------------------|--------------------------------------|
| `selection.png`   | Sélection                    | centre                               |
| `pipette.png`     | Pipette                      | coin bas gauche (pointe)             |
| `pot.png`         | Pot de peinture              | coin bas gauche (goutte)             |
| `main.png`        | Main (ouverte)               | centre                               |
| `main_fermee.png` | Main pendant le déplacement  | centre                               |

- Format PNG avec fond transparent, idéalement **32 x 32 pixels** (taille des curseurs du système ;
  une autre taille est redimensionnée et peut devenir floue).
- Si le point actif d'une image n'est pas à l'endroit indiqué, il se règle dans `Icones.curseur()`.
- Le dossier est cherché depuis le dossier où on lance `java` : lancer le programme depuis la racine du projet.
- Indiquer ici la source et la licence des images si elles ne sont pas de nous.
