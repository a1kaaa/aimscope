# Journal de bord

> Une entrée par séance de travail, la plus récente en bas.
> 
> Avant : je note ce que je vise. Après : fait, bloqué, résolu

### Avancement

| Étape | Période | Statut |
|---|---|---|
| Étape 0 : Environnement | 8-27 déc. |  ✅|
| Étape 0 bis : Dépôt et squelette | 8-27 déc. |  ✅|
| Brique 1 : Le jeu en Java | 8-27 déc. |  ✅|
| Brique 2 : Capture C et serveur | 28 déc. - 24 janv. |  |
| Brique 3 : Analyse Python | 25 janv. - 14 févr. |  |
| **Dossiers d'Alternance** | **15 févr.** |  |
| Brique 4 : Coach | 15 févr. - 14 mars |  |
| Brique 5 : Démos CS2 | 15-31 mars |  |
| Option : Banc de latence | avril |  |


### Mon matériel et mes réglages

| Élément | Valeur |
|---|---|
| Souris | WLMouse Beast X 8K |
| DPI réel | 800 |
| Polling rate | 1 000 Hz pour le projet (8 000 Hz d'origine) |
| Sensibilité CS2 | 1,11 (eDPI 888) |
| Sensibilité Valorant | ≈ 0,349 (équivalent calculé : 1,11 / 3,18) |
| cm/360 | 46,81 |
| Écran | 280 Hz |
| Précision du pointeur Windows | désactivée (pas d'accélération) |


### Décisions prises

| Date | Décision | Pourquoi |
|---|---|---|
| 2026-12-08 | Polling rate bridé à 1 000 Hz pour le projet | Fréquence standard des souris gaming et référence des mesures de la brique 2 ; 8 000 Hz multiplierait par 8 le volume de données |
| 2026-12-28| Limitation du flcik à 30°, une seule taille de cible pour ce scénario | Instaurer une régularité, et en vrai pas intéressant de mesurer des flicks trop grands non plus je pense (à modifier plus tard, au pire)|
| 2026-12-30| Passer en 240fps / 240hz | Éviter les problèmes de VSync potentiels|

---

## Traces

> ### 2026/12/08 - 18:05-22:00
> 
> - **Tâche** : Installer l'environnement, setup IntelliJ et les dépendances C
> 
> - **Objectif du jour** : Finir tout le squelette ainsi que l'installation de l'environnement
> 
> J'ai installé les dépendances nécessaires affichées dans la section "Stack" du rapport.
> J'ai également commencé à toucher 

>### 2026/12/10 - 20:05-22:15 
>- Tâche : commencer le jeu
>- Objectif : ouvrir une fenêtre OpenGL
>
> J'ai pris les dépendances nécessaires sur le site de LWJGL. 
> 
> Ensuite, je cherche à afficher une fenêtre OpenGL avec un fond coloré. J'ai réussi à l'afficher
> 
> J'ai rédigé les squelettes du render.

>### 2026/12/11 - 18:55-23:45
> - Tâche : commencer le jeu
> - Objectif : avoir une pièce de 4 murs.
> 
> J'ai eu une pièce avec : murs, sol, plafond, sphère

> ### 2026/12/16 - 16:35-18:30 & 21:00-00:00
> - Tâche : géométrie en angles : implémentation du yaw (avec des **double**, calcul en degré). Peut-être aussi avoir une caméra ?
> - Objectif : avoir au moins un système d'angle propre
>
> Première session : j'ai réussi à faire tous les calculs angulaires (commité à ~21h)
> 
> Deuxième session : je crois me souvenir que j'avais commencé à travailler sur papier car j'ai retrouvé des notes

> ### 2026/12/27 - 19:00-00:30
> - Tâche : faire la caméra + la sensibilité
> - Objectif : avoir la caméra et la sensibilité fonctionnelles
> 
> J'ai passé du temps sur papier pour faire les calculs et poser le problème. J'ai ensuite appliqué ces calculs.
> 
> Vérifié avec le test de la règle !
> 
> - Implémentation du scénario 1wall2targets horizontal : jouable !
> 
> - "Améliorations" graphique
> 
> - Création de la branche flick pour 
> 
> _J'ai bu énormément de café c'est terrible_

> ### 2026/12/28 - 21:00-00:30
> - Tâche : Le scénario flick
> - Objectif : avoir un flick jouable, avec un plan de cibles équilibré
>
> J'ai un flick jouable, un plan de cibles équilibré, un Vec3 qui est complet.
> Je commence le tracking et je continue sur papier jusqu'à 00h30-1h ?

> ### 2026/12/29 - 19:15-00:00
> 
>- Tâche : le scénario tracking.
>- Objectif : avoir un tracking jouable, de préférence assez régulier (faire de l'evasive serait un bonus, mais pas pour tout de suite je pense)
>
>J'ai réussi à faire un tracking très fluide, merci les maths sur papier d'hier :')

> ### 2026/12/30 - 20:00-23:00
> - Tâche : Finir le menu commencé hier
> - Objectif : finir le jeu pour commencer le C
>
> J'ai pu faire un menu assez clair même si moche, il contient tout ce dont j'ai besoin.
> Je peux donc attaquer le C, je ne pense rien rajouter au jeu actuellement (à part peut-être un écran titre ?). J'ai aussi fait une persistance des settings.

> ### 2026/12/31 - 19:00-23:45
> - Tâche : Commencer le C / tampon circulaire
> - Objectif : un thread écrit, un autre lit, sans verrou et sans perdre un seul échantillon
>
> J'ai bien un tampon circulaire 

> ### 2027/01/01 - 15:00-21:00 
> - Tâche : la capture de la souris en C (`aimcap`) + l'outil de mesure (`aimcap-probe`)
> - Objectif : recevoir tous les mouvements de ma souris à 1 000 Hz, sans en perdre un seul
>
> Première session : j'ai ma DLL `aimcap.dll`. Elle capture la souris dans son propre thread et range chaque mouvement, avec son heure, dans le tampon circulaire d'hier.
>
> Deuxième session : j'ai fait `aimcap-probe`, un petit outil qui mesure la souris sans lancer le jeu. Résultat sur 10 s :
> - intervalle médian : 1,000 ms, donc bien 1 000 Hz
> - 0 perte

> ### 202701/02 - 00:05-01:30 & 12:30-17:16
> Continuation, Pont FFM, peut-être évéments et formats de session