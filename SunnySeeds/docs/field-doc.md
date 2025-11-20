# Classe : Field hérite de Building

## Qu'est-ce qu'elle représente ?
Un champ qui peut être sec, humide, arrosé, planté et prêt à récolter.

## Méthodes
### - canPlant(Plant plant)
    Règles :
    - retourne true si :
        - une plante est donnée en paramètre
        - le champ n'a pas déjà une plante
        - le champ est humide
        - le niveau d'eau est supérieur à 0
    - sinon false

### - plant(Plant plant)
    Règles :
    - Ne fait rien, si canPlant renvoie false
    - Sinon :
        - le champ fait pousser la plante donnée
        - le champ est considéré comme utilisé, son état change

### - water()
    Règles :
    - Arrose le champ s'il a besoin de plus de 0 d'eau
    - Change l'état du champ sur "humide"
    - Met à jour le label du bouton arrosé, et de l'interface
    - Retourne la quantité d'eau demandée par le champ

### - drainWater(float drainPerSecond, float delta)
    Règles :
    - On ne fait rien si :
        - La plante ne consomme pas d'eau ou que le champ n'a plus d'eau
    - Retirer l'eau/h du champ, valeur définit pour chaque plantes
    - Si le champ n'a plus d'eau :
        - On force le waterLevel à 0
        - On passe le champ en DRY
        - On reset le buffer
        - On met à jour le coût d'arrosage

### - updateGrowth(float delta)
    Règles :
    - Détermine si le champ est planté et humide
    - Calcule le débit d’eau par seconde si la plante n’est pas encore mûre
    - Si le champ est humide, planté et que le niveau d’eau > 0 :
        - met à jour la plante
        - met à jour la progression de croissance
    - Si le champ est humide :
        - consomme l’eau via drainWater

### - canHarvest()
    Règles :
    - Retourne true si :
        - le champ est en état PLANTED
        - une plante est présente
        - la plante est mûre
    - Sinon retourne false

### - harvest()
    Règles :
    - Ne fait rien et retourne null si canHarvest() est false
    - Sinon :
        - crée une ResourceStack avec le type de ressource et le rendement de la plante
        - vide le champ (supprime la plante, remet l’état en EMPTY, reset la progression)
        - retourne la ResourceStack récoltée

### - createPlant(ResourceType type)
    Règles :
    - Instancie une nouvelle plante en fonction du type :
        - WHEAT → nouvelle Wheat
        - CARROT → nouvelle Carrot
    - Retourne null si le type n’est pas géré

### - renderUI(Stage uiStage)
    Règles :
    - Reset le label de coût d’arrosage
    - Initialise les polices
    - Crée le layout principal du panneau
    - Ajoute les titres (nom, état, niveau du champ)
    - Affiche le statut d’eau
    - Ajoute le contenu spécifique selon l’état du champ (sec, humide, planté)
    - Ajoute le bouton d’upgrade
    - Ajoute le bouton de fermeture
    - Ajoute l’UI du champ à la scène donnée

### - initFonts()
    Règles :
    - Charge les différentes variantes de la police Nunito
    - Crée les BitmapFont utilisées dans l’UI :
        - blackFont, extraBoldFont, boldFont, mediumFont, smallFont
    - Libère les générateurs de polices après création

### - createLayout(Stage uiStage)
    Règles :
    - Crée le Group racine de l’UI du champ
    - Charge et affiche le background principal
    - Centre le panneau dans la fenêtre
    - Charge les textures communes (eau, graines, pièces, fond de ligne de culture)
    - Initialise la liste des types de plantes disponibles (blé, carotte)

### - addTitles()
    Règles :
    - Affiche le titre "Champ" centré en haut du panneau
    - Calcule le texte d’état :
        - "Humide"/"Sec" selon l’humidité
        - ou le nom de la plante si le champ est planté et humide
    - Affiche l’état du champ (stateText) centré
    - Affiche le niveau du champ ("Level X") centré

### - addWaterStatus()
    Règles :
    - Affiche une icône d’eau
    - Affiche le texte "waterLevel/MAX_WATER"
    - Positionne ces éléments au-dessus de la partie centrale de l’UI

### - refreshWaterLabel()
    Règles :
    - Si un label d’eau existe :
        - met à jour son texte avec "waterLevel/MAX_WATER"

### - refreshWaterButtonCost()
    Règles :
    - Si un label de coût d’arrosage existe :
        - calcule l’eau manquante (MAX_WATER - waterLevel)
        - met à jour le texte du label avec cette valeur
        - recalcule la taille du label

### - addStateSpecificContent(Stage uiStage)
    Règles :
    - Si le champ est planté :
        - affiche l’UI de champ planté (buildPlantedUI)
    - Sinon, si le champ est humide :
        - affiche l’UI de choix de culture (buildWetUI)
    - Sinon (champ sec) :
        - affiche l’UI de champ sec (buildDryUI)

### - addUpgradeButton(Stage uiStage)
    Règles :
    - Affiche le bouton "Améliorer" avec son icône de pièce et le coût d’upgrade
    - Au clic :
        - vérifie le niveau de la maison requis
        - vérifie que la grange a assez de pièces
        - retire les pièces nécessaires
        - appelle upgrade()
        - si upgrade réussi :
            - affiche un message de succès
            - recrée l’UI du champ

### - addCloseButton(Stage uiStage)
    Règles :
    - Affiche un bouton "X" en haut à droite du panneau
    - Au clic :
        - nettoie la scène UI
        - demande au GameState de désélectionner le bâtiment courant

### - centerUiRoot(Stage uiStage)
    Règles :
    - Récupère la taille du viewport
    - Positionne le Group racine au centre de l’écran

### - centerLabelHorizontally(Label label, float y)
    Règles :
    - Calcule la largeur réelle du label
    - Le centre horizontalement par rapport au background
    - Place le label à la position verticale donnée (y)

### - createSmallIcon(Texture texture)
    Règles :
    - Crée une Image à partir de la texture donnée
    - Conserve le ratio largeur/hauteur
    - Force la hauteur à SMALL_ICON_HEIGHT
    - Retourne l’Image redimensionnée

### - buildWetUI(FarmHouse farmhouse, Stage uiStage)
    Règles :
    - Calcule la position de la première ligne de culture
    - Récupère le niveau de la maison
    - Pour chaque type de plante disponible :
        - détermine si elle est débloquée (carottes à partir du niveau 2)
        - ajoute une ligne de culture avec coûts et bouton de plantation

### - setContext(GameState gameState, int col, int row)
    Règles :
    - Associe le champ à un GameState
    - Sauvegarde les coordonnées du champ dans la grille (col, row)

### - addCropRow(Plant template, Supplier<Plant> supplier, float y, Stage uiStage, boolean unlocked)
    Règles :
    - Affiche le fond de ligne de culture
    - Affiche le nom de la culture
    - Affiche :
        - la consommation d’eau par heure
        - le coût en graines
        - le coût en pièces
    - Affiche un bouton rond à droite :
        - actif si la culture est débloquée
        - grisé sinon
    - Affiche dynamiquement l’icône de la ressource récoltée (blé, carotte…)
    - Si la culture est débloquée :
        - au clic sur le bouton rond, appelle plantCrop(...) pour planter

### - plantCrop(Supplier<Plant> supplier, Stage uiStage)
    Règles :
    - Ne fait rien si le GameState est manquant
    - Crée une nouvelle instance de plante depuis le supplier
    - Vérifie que le champ peut planter cette plante (canPlant)
    - Vérifie dans la grange :
        - qu’il y a assez de graines du bon type
        - qu’il y a assez de pièces
    - Retire les graines et pièces nécessaires
    - Demande au GameState de planter sur ce champ (plantOnField(col, row, plant))
    - Rafraîchit l’UI du champ

### - buildDryUI(Stage uiStage)
    Règles :
    - Affiche un message expliquant que le champ est sec
    - Affiche le bouton "Arroser" avec :
        - icône d’eau
        - coût en eau = MAX_WATER - waterLevel
    - Au clic sur "Arroser" :
        - vérifie que la grange a assez d’eau
        - appelle gameState.waterField(col, row)
        - recrée l’UI du champ

### - buildPlantedUI(Stage uiStage)
    Règles :
    - Affiche un bloc "État" :
        - "Prêt à être récolté" si récoltable
        - "A besoin d’eau" si le champ est sec ou vide
        - "En croissance" sinon
    - Affiche un bloc "Consommation en eau" avec la conso /h de la plante
    - Affiche un bouton "Récolter" :
        - actif uniquement si la plante est prête
        - vérifie la place dans la grange avant de récolter
    - Affiche un bouton "Annuler" :
        - annule la culture en cours et vide le champ
    - Affiche un bouton "Arroser" :
        - montre le coût en eau pour remplir le champ
        - au clic, vérifie l’eau en grange et appelle waterField
        - recrée l’UI du champ
