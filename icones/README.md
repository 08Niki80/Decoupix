# Icônes des outils

Images chargées par `src/appli/utils/Icones.java` (commun aux modes Découpe et Calque), utilisées comme curseur de souris
et comme icône sur les boutons d'outils. Une image absente est remplacée par le curseur standard de Java.

| Fichier           | Outil                        | Point actif (endroit qui « clique ») |
|-------------------|------------------------------|--------------------------------------|
| `selection.png`   | Sélection                    | centre                               |
| `pipette.png`     | Pipette                      | coin bas gauche (pointe)             |
| `pot.png`         | Pot de peinture              | coin bas gauche (goutte)             |
| `main.png`        | Main (déplacer l'image, les deux modes) | centre                    |
| `loupe_plus.png`  | Zoom avant (les deux modes)  | (bouton seulement)                   |
| `loupe_moins.png` | Zoom arrière (les deux modes) | (bouton seulement)                  |
| `crayon.png`      | Crayon (mode Calque), et repère du calque actif | coin bas gauche (pointe) |
| `oeil.png`        | Calque affiché (mode Calque) | (bouton seulement)                   |
| `oeil_ferme.png`  | Calque caché (mode Calque)   | (bouton seulement)                   |
| `gomme.png`       | Gomme (mode Calque)          | coin bas gauche (centre de la zone gommée) |
| `copier.png`      | Copier le calque             | (bouton seulement)                   |
| `coller.png`      | Coller le calque             | (bouton seulement)                   |
| `balai.png`       | Vider le calque actif        | (bouton seulement)                   |
| `fleche_haut.png` | Passer le calque devant (16 x 16) | (bouton seulement)              |
| `fleche_bas.png`  | Passer le calque derrière (16 x 16) | (bouton seulement)            |
| `forme_libre.png`, `forme_points.png`, `forme_rectangle.png`, `forme_cercle.png` | Liste « Forme » du mode Calque (16 x 16) | (liste seulement) |

- Format PNG avec fond transparent, idéalement **32 x 32 pixels** (taille des curseurs du système ;
  une autre taille est redimensionnée et peut devenir floue).
- Si le point actif d'une image n'est pas à l'endroit indiqué, il se règle dans `majCurseur()` de `PanelDecoupe` ou `PanelDessin`.
- Le dossier est cherché depuis le dossier où on lance `java` : lancer le programme depuis la racine du projet.
- Indiquer ici la source et la licence des images si elles ne sont pas de nous.
