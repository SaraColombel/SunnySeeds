## Classe Mill
Représente le moulin : consomme du blé pour produire de la farine après un certain temps, avec une UI dédiée.

### - Mill(int tileX, int tileY, int tileWidth, int tileHeight, int maxLevel, FarmHouse farmhouse)
    Règles :
    - Initialise le moulin avec :
        - position / taille en tuiles
        - niveau max et coût d’upgrade
        - référence à la maison (FarmHouse) pour les conditions de déblocage
    - Configure les paramètres de base :
        - wheatCostPerFlour = 10
        - flourProduced = 1
        - millingDurationHours = 6

---

## Interface principale

### - renderUI(Stage uiStage)
    Règles :
    - Initialise les polices
    - Si la maison est niveau < 2 :
        - affiche un message "Débloquez la maison niveau 2." et quitte
    - Crée le layout (fond + icônes)
    - Ajoute les titres (nom, état, niveau)
    - Si une mouture est en cours ou terminée :
        - affiche l’UI "utilisé" (buildMillUsedUI)
      Sinon :
        - affiche l’UI "au repos" (buildMillRestUI)
    - Ajoute le bouton d’upgrade
    - Ajoute l’UI du moulin au Stage

---

## Gestion des polices / layout

### - initFonts()
    Règles :
    - Charge les polices Nunito
    - Crée les BitmapFont :
        - blackFont, extraBoldFont, boldFont, mediumFont, smallFont
    - Libère les générateurs de polices

### - createLayout(Stage uiStage)
    Règles :
    - Crée le Group racine de l’UI (uiRoot)
    - Charge et affiche le background principal
    - Centre le panneau dans le Stage
    - Charge les textures des icônes :
        - pièces, blé, farine, horloge

### - addTitles()
    Règles :
    - Affiche le titre "Moulin" centré en haut
    - Affiche l’état courant centré :
        - "Terminé" si millingCompleted
        - "En cours" si millingInProgress
        - "Au repos" sinon
    - Affiche le niveau ("Level X") sous l’état

---

## États du moulin

### - buildMillRestUI(Stage uiStage)
    Règles :
    - Affiche une carte centrale "Farine" avec :
        - titre "Farine"
        - icône de farine
        - quantité produite par batch (flourProduced)
        - durée de mouture (millingDurationHours)
    - Ajoute un bouton "Moudre" avec :
        - icône de blé
        - coût en blé (wheatCostPerFlour)
    - Au clic sur le bouton, le texte ou l’icône :
        - appelle handleGrindClick(uiStage)

### - buildMillUsedUI()
    Règles :
    - Affiche un indicateur graphique de farine en production / prête
    - Si la mouture n’est pas terminée :
        - affiche "Temps restant :" et le temps restant formaté
    - Ajoute un bouton :
        - texte "En cours..." si non terminé (bouton désactivé)
        - texte "Récupérer" si terminé
    - Si terminé :
        - clic sur le bouton ou le texte → handleCollect(stage)

---

## Logique de temps / progression

### - setMillingTimeRemaining(float hoursLeft)
    Règles :
    - Met à jour le temps restant en heures (min 0)
    - Si un label de temps existe dans l’UI :
        - met à jour son texte avec le format hh/hh ou mm/min

### - hasCollectibleFlour()
    Règles :
    - Retourne true si :
        - la mouture est terminée
        - et qu’un batch de farine est en attente (flourBatchPending > 0)

### - update(float delta)
    Règles :
    - Ne fait rien si aucune mouture n’est en cours
    - Convertit delta en heures de jeu (delta / SECONDS_PER_GAME_HOUR)
    - Diminue timeRemainingHours en conséquence (jamais < 0)
    - Met à jour l’affichage du temps restant si le label existe
    - Quand le temps atteint 0 :
        - arrête la mouture (millingInProgress = false)
        - marque la mouture comme terminée (millingCompleted = true)

### - startMilling(Barn barn, Stage uiStage)
    Règles :
    - Passe le moulin en état :
        - millingInProgress = true
        - millingCompleted = false
    - Prépare le batch de farine à produire (flourBatchPending = flourProduced)
    - Retire le blé nécessaire (wheatCostPerFlour) de la grange
    - Initialise le temps restant à millingDurationHours
    - Affiche un message de succès (blé consommé)
    - Loggue l’action dans la console
    - Réinitialise l’UI du moulin (clear + renderUI)

### - formatDuration(float hours)
    Règles :
    - Convertit un nombre d’heures en minutes entières
    - Retourne une chaîne :
        - "XhYY" si heures et minutes > 0
        - "Xh" si uniquement des heures
        - "YYmin" si uniquement des minutes

---

## Gestion de la collecte et du lancement

### - handleCollect(Stage uiStage)
    Règles :
    - Ne fait rien si :
        - la mouture n’est pas terminée
        - ou qu’aucune farine n’est en attente
    - Vérifie la présence de GameState et de la grange :
        - sinon → message d’erreur adapté
    - Crée une pile de farine (flourBatchPending)
    - Vérifie si la grange peut la stocker :
        - sinon → message "Pas assez de place pour la farine"
    - Stocke la farine dans la grange
    - Reset l’état :
        - millingCompleted = false
        - flourBatchPending = 0
    - Affiche un message "Farine récupérée"
    - Réinitialise l’UI (clear + renderUI)

### - handleGrindClick(Stage uiStage)
    Règles :
    - Vérifie que la maison est au niveau 2 minimum
    - Vérifie la présence de GameState et de la grange :
        - sinon → message d’erreur et log
    - Récupère la quantité de blé disponible
        - si < wheatCostPerFlour → message "Pas assez de blé"
    - Prépare une pile de farine simulée (flourProduced) pour vérifier la capacité
        - si la grange ne peut pas la stocker → message "Pas assez de place"
    - Si tout est bon :
        - lance la mouture via startMilling(barn, uiStage)

### - attachClick(Actor actor, Stage uiStage, Runnable action)
    Règles :
    - Ne fait rien si l’actor ou l’action est null
    - Active le clic sur l’actor
    - Ajoute un ClickListener qui exécute action.run() au clic

---

## Upgrade & helpers UI

### - addUpgradeButton()
    Règles :
    - Affiche un bouton "Améliorer" en bas de l’UI :
        - avec icône de pièce
        - et prix courant (getUpgradeCost)
    - Au clic :
        - appelle upgrade()
        - met à jour l’affichage du prix

### - createSmallIcon(Texture texture)
    Règles :
    - Crée une Image à partir d’une texture
    - Conserve le ratio largeur/hauteur
    - Fixe la hauteur à SMALL_ICON_HEIGHT
    - Retourne l’Image redimensionnée

### - centerUiRoot(Stage uiStage)
    Règles :
    - Récupère la taille du viewport
    - Centre uiRoot à l’écran

### - centerLabelHorizontally(Label label, float y)
    Règles :
    - Calcule la taille du label
    - Centre horizontalement par rapport au background
    - Positionne le label à la hauteur donnée
