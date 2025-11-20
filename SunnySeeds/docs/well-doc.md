## Classe Well
Représente le puits : stock d’eau, recharge passive, interface de stockage vers la grange.

### - Well(int tileX, int tileY, int tileWidth, int tileHeight, int maxWater, double refillRate, int maxLevel, FarmHouse farmhouse)
    Règles :
    - Initialise le puits avec :
        - sa position et sa taille en tuiles
        - son stock max d’eau (maxWater)
        - sa vitesse de recharge (refillRate en eau/sec)
        - son niveau max et son coût d’upgrade
    - Le stock d’eau (currentWater) démarre à 0

### - drawWater(int requestedAmount)
    Règles :
    - Ne fait rien et retourne 0 si :
        - la quantité demandée est ≤ 0
        - le puits est vide
    - Sinon :
        - calcule la quantité réellement tirée (min(stock, demandé))
        - réduit currentWater de cette quantité
        - retourne la quantité d’eau tirée

### - collectWater(Barn barn, int requestedAmount)
    Règles :
    - Ne fait rien et retourne 0 si :
        - la grange est null
        - la quantité demandée ≤ 0
        - le puits est vide
    - Calcule la quantité max tirable du puits (min(stock du puits, demandé))
    - Calcule la place libre en eau dans la grange
    - Détermine la quantité réellement stockée (min(maxFromWell, freeSpace))
    - Si > 0 :
        - réduit currentWater
        - ajoute l’eau à la grange
        - joue le son du puits via le GameState
    - Retourne la quantité effectivement stockée

### - refill(float delta)
    Règles :
    - Ne fait rien si :
        - le puits est déjà plein
        - la vitesse de recharge ≤ 0
        - delta ≤ 0
    - Ajoute refillRate * delta dans un accumulateur (refillAccumulator)
    - À chaque fois que l’accumulateur dépasse 1 :
        - convertit la partie entière en unités d’eau
        - les ajoute au stock (sans dépasser maxWater)
        - conserve la partie décimale dans l’accumulateur

### - update(float delta)
    Règles :
    - Recharge le puits via refill(delta)
    - Si l’UI du puits est ouverte :
        - met à jour le label "currentWater/maxWater"
        - met à jour le label de stock pour le bouton "Stocker"

---

## Interface utilisateur

### - renderUI(Stage uiStage)
    Règles :
    - Initialise les polices
    - Crée le layout et le background de l’UI
    - Ajoute les titres (nom du puits + niveau)
    - Construit le contenu principal (texte + bouton "Stocker")
    - Ajoute le bouton d’upgrade
    - Ajoute le bouton de fermeture
    - Affiche le statut d’eau (icône + texte)
    - Ajoute l’UI à la scène

### - initFonts()
    Règles :
    - Charge les polices Nunito (Light, Regular, Bold, Black, Medium)
    - Crée les BitmapFont utilisées :
        - blackFont, boldFont, mediumFont, smallFont
    - Libère les générateurs de polices

### - createLayout(Stage uiStage)
    Règles :
    - Crée le Group racine de l’UI du puits
    - Charge et affiche le background principal
    - Centre le panneau dans la fenêtre
    - Charge les textures des icônes (pièces, eau)

### - addTitles()
    Règles :
    - Affiche le titre "Puit" centré en haut
    - Affiche le niveau du puits ("Level X") centré en dessous

### - addWaterStatus()
    Règles :
    - Affiche une icône d’eau
    - Affiche le texte "currentWater/maxWater"
    - Positionne ces éléments au-dessus de la zone centrale de l’UI

### - createSmallIcon(Texture texture)
    Règles :
    - Crée une Image à partir d’une texture
    - Conserve le ratio largeur/hauteur
    - Force la hauteur à SMALL_ICON_HEIGHT
    - Retourne l’Image redimensionnée

### - buildWellUI(Stage uiStage)
    Règles :
    - Affiche un texte d’info expliquant le rôle du puits et du stockage
    - Affiche un bouton "Stocker" :
        - montre l’icône d’eau et le stock actuel du puits
    - Au clic sur "Stocker" :
        - vérifie que GameState et Barn existent
        - si le puits est vide → message "Puits vide"
        - appelle collectWater(...) avec tout le stock disponible
        - si de l’eau a été stockée → message de succès
        - sinon → message "Grange pleine"
        - recrée l’UI du puits

### - addUpgradeButton(Stage uiStage)
    Règles :
    - Affiche le bouton "Améliorer" avec :
        - icône de pièce
        - prix d’upgrade courant
    - Au clic sur n’importe quel élément du bloc (bouton, texte, pièce, prix) :
        - vérifie que la maison est au niveau requis
        - vérifie que la grange a assez de pièces
        - retire les pièces
        - appelle upgrade()
        - si l’upgrade réussit :
            - joue le son d’upgrade
            - affiche "Puits amélioré"
            - met à jour le prix affiché

### - addCloseButton(Stage uiStage)
    Règles :
    - Affiche un bouton "X" en haut à droite du panneau
    - Au clic :
        - nettoie la scène UI (ferme la fenêtre du puits)

### - centerUiRoot(Stage uiStage)
    Règles :
    - Récupère la taille du viewport
    - Centre le Group racine (uiRoot) dans l’écran

### - centerLabelHorizontally(Label label, float y)
    Règles :
    - Calcule la taille du label
    - Centre horizontalement par rapport au background
    - Positionne le label à la hauteur donnée (y)
