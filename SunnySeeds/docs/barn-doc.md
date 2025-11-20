## Classe Barn
Représente la grange : stockage des ressources, capacités max, affichage de l’inventaire et upgrade.

### - Barn(int tileX, int tileY, int tileWidth, int tileHeight, int maxLevel)
    Règles :
    - Initialise la grange avec sa position, sa taille, son niveau max et son coût d’upgrade
    - Crée les maps de stockage et de capacités
    - Appelle initStorage() pour initialiser quantités et capacités

### - initStorage()
    Règles :
    - Pour chaque type de ressource :
        - initialise la quantité stockée à 0
        - initialise la capacité max via getDisplayCapacity(type)

### - canStore(ResourceStack stack)
    Règles :
    - Retourne false si la pile est null ou vide
    - Calcule :
        - la quantité déjà stockée pour ce type
        - la capacité max de ce type
    - Retourne true si current + amount ≤ capacité max, sinon false

### - store(ResourceStack stack)
    Règles :
    - Ne fait rien si la pile est null ou vide
    - Ne fait rien si canStore(stack) est false
    - Sinon, ajoute la quantité à la ressource correspondante

### - remove(ResourceType type, int amount)
    Règles :
    - Ne fait rien si amount ≤ 0
    - Retire jusqu’à amount de la ressource (sans passer sous 0)

### - isFull(ResourceType type)
    Règles :
    - Retourne true si la quantité stockée est ≥ à la capacité max pour ce type

### - onClick()
    Règles :
    - Délègue au comportement de base (ABuilding.onClick)
    - Utilisé pour gérer l’ouverture de l’UI de la grange

### - upgrade()
    Règles :
    - Tente d’augmenter le niveau via super.upgrade()
    - Si l’upgrade réussit :
        - met à jour toutes les capacités max via refreshCapacities()
    - Retourne true si la grange a été améliorée

### - renderUI(Stage uiStage)
    Règles :
    - Initialise les polices (initFonts) et les textures (initTextures)
    - Crée le Group racine et le background
    - Centre le panneau dans le Stage
    - Ajoute :
        - le header (titre + niveau)
        - la liste des ressources (addResourceList)
        - le bouton d’upgrade
        - le bouton de fermeture
    - Ajoute l’UI de la grange au Stage

### - initFonts()
    Règles :
    - Charge les polices Nunito
    - Crée les BitmapFont utilisées :
        - levelFont, rowFont, blackFont, mediumFont, smallFont
    - Libère les générateurs de polices

### - initTextures()
    Règles :
    - Charge les textures :
        - fond de ligne (barnBg), pièce, graines, blé, carotte, eau, farine
    - Remplit la map resourceIcons pour associer chaque ResourceType à son icône

### - addHeader()
    Règles :
    - Affiche le titre "Grange" centré en haut
    - Affiche le niveau actuel ("Level X") centré en dessous

### - addResourceList()
    Règles :
    - Définit l’ordre d’affichage des ressources
    - Récupère le niveau du joueur (getPlayerLevel)
    - Pour chaque ressource :
        - vérifie si elle est débloquée (getResourceUnlockLevel)
        - si oui, ajoute une ligne via addResourceRow
        - décale la position verticale pour la ligne suivante

### - addResourceRow(ResourceType type, float y)
    Règles :
    - Ajoute le fond de ligne centré
    - Ajoute l’icône de la ressource
    - Ajoute le nom de la ressource (displayName)
    - Affiche la quantité sous forme "current/max" à droite

### - getDisplayCapacity(ResourceType type)
    Règles :
    - Calcule la capacité max en fonction du niveau de la grange et du type :
        - MONEY : 500 + 500 par niveau supplémentaire
        - WATER : 200 + 300 par niveau supplémentaire
        - autres : 100 + 100 par niveau supplémentaire

### - getPlayerLevel()
    Règles :
    - Retourne le niveau global de la ferme via GameState si disponible
    - Sinon, retourne le niveau de la grange

### - getResourceUnlockLevel(ResourceType type)
    Règles :
    - Retourne le niveau requis pour afficher une ressource :
        - CARROT, CARROT_SEED, FLOUR → niveau 2
        - toutes les autres → niveau 1

### - refreshCapacities()
    Règles :
    - Pour chaque type de ressource :
        - recalcule et met à jour la capacité max via getDisplayCapacity

### - addUpgradeButton(Stage uiStage)
    Règles :
    - Affiche le bouton "Améliorer" + icône de pièce + prix
    - Au clic :
        - vérifie que la maison a au moins le niveau (level + 1)
        - vérifie que la grange a assez de pièces
        - retire le coût en pièces
        - appelle upgrade()
        - si succès :
            - affiche "Grange améliorée"
            - vide le Stage et recrée l’UI de la grange

### - addCloseButton(Stage uiStage)
    Règles :
    - Affiche un bouton "X" en haut à droite du panneau
    - Au clic :
        - efface le Stage (ferme l’UI de la grange)

### - centerUiRoot(Stage uiStage)
    Règles :
    - Récupère la taille du viewport
    - Centre le Group racine (uiRoot) dans l’écran

### - centerLabelHorizontally(Label label, float y)
    Règles :
    - Calcule la taille réelle du label
    - Centre horizontalement par rapport au background
    - Positionne le label à la hauteur donnée

### - createSmallIcon(Texture texture)
    Règles :
    - Crée une Image à partir d’une texture
    - Conserve le ratio largeur/hauteur
    - Fixe la hauteur à SMALL_ICON_HEIGHT
    - Retourne l’Image redimensionnée
