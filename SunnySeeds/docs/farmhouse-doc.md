## Classe FarmHouse
Représente la maison du joueur.  
Deux rôles principaux :
- Centre de progression (upgrade de la ferme, déblocage de contenus).
- Marché où l’on peut **acheter** et **vendre** des ressources via une interface dédiée.

---

### - FarmHouse(...)
    Règles :
    - Initialise la maison avec :
        - position et taille sur la map
        - niveau max
        - coût d’upgrade initial (350)
    - Crée les tables de prix d’achat/vente
    - Stocke une référence vers le GameState
    - Appelle initDefaultPrices()

---

### - setGameState(GameState gameState)
    Règles :
    - Injecte le GameState pour que la maison puisse :
        - accéder à la grange
        - lire / modifier l’argent
        - jouer des sons, etc.

---

### - initDefaultPrices()
    Règles :
    - Définit les prix d’achat par défaut :
        - WHEAT_SEED, CARROT_SEED, WATER, WHEAT
    - Définit les prix de vente par défaut :
        - WHEAT, WHEAT_SEED, CARROT, FLOUR

---

### - canBuy(ResourceType type, int amount, ResourceStack playerMoney, Barn barn)
    Règles :
    - Retourne true si :
        - amount > 0
        - la ressource est achetable
        - le joueur a assez d’argent
        - la grange a assez de place pour stocker la quantité
    - Sinon false

---

### - canSell(ResourceType type, int amount, Barn barn)
    Règles :
    - Retourne true si :
        - amount > 0
        - la grange possède au moins amount de cette ressource
        - la ressource a un prix de vente > 0
    - Sinon false

---

### - buy(ResourceType type, int amount, Barn barn)
    Règles :
    - Calcule le coût total pour la quantité demandée
    - Vérifie que la grange peut stocker la ressource
    - Si OK :
        - ajoute la ressource dans la grange
        - joue le son d’achat via le GameState
        - retourne le coût total (à retirer de l’argent du joueur)
    - Sinon :
        - ne fait rien
        - retourne -1

---

### - sell(ResourceType type, int requestedAmount, Barn barn)
    Règles :
    - Limite la vente à la quantité réellement disponible
    - Retire la ressource du Barn
    - Calcule le revenu total
    - Si revenu > 0 :
        - joue le son de vente via le GameState
    - Retourne le revenu à ajouter à l’argent du joueur

---

### - onClick()
    Règles :
    - Réinitialise showMarket à false (vue “Maison” par défaut)
    - Bascule la sélection du bâtiment

---

### - renderUI(Stage uiStage)
    Règles :
    - Réinitialise l’UI de la maison :
        - initFonts()
        - createLayout()
    - Si showMarket == false :
        - affiche la vue “Maison” :
            - addTitles()
            - addHouse()
            - addResources()
            - addUpgradeButton()
    - Si showMarket == true :
        - affiche la vue “Marché” :
            - addMarketHeader()
            - addTradeTabs()
            - initMarketTextures()
            - addTradeCards()
    - Dans tous les cas :
        - ajoute les icônes d’onglets (Maison/Marché) via addTabIcons()
        - ajoute le bouton de fermeture via addCloseButton()
        - ajoute uiRoot au Stage

---

### - initFonts()
    Règles :
    - Charge et crée toutes les polices utilisées :
        - bigFont (titre)
        - mediumBigFont (sous-titres)
        - mediumFont (labels importants)
        - smallFont (texte de cartes / labels secondaires)
    - Libère les générateurs après usage

---

### - createLayout(Stage uiStage)
    Règles :
    - Choisit le fond en fonction de la vue :
        - bgHomeTex pour la vue “Maison”
        - bgMarketTex pour la vue “Marché”
    - Crée l’Image de background
    - Redimensionne et centre le panneau via centerUiRoot()

---

### - addTabIcons(Stage uiStage)
    Règles :
    - Ajoute 2 icônes :
        - Maison (tabHomeIcon)
        - Marché (tabMarketIcon)
    - Positionne les icônes différemment selon la vue active
    - Clic sur l’icône Maison :
        - passe showMarket à false
        - reconstruit l’UI
    - Clic sur l’icône Marché :
        - passe showMarket à true
        - reconstruit l’UI

---

### - addCloseButton(Stage uiStage)
    Règles :
    - Ajoute un label “X” en haut à droite
    - Clic :
        - clear le Stage
        - notifie le GameState via gameState.onHouseClosed()

---

### - addTitles()
    (Vue “Maison”)
    Règles :
    - Affiche :
        - “Maison” en titre principal
        - le nom de la ferme (“La ferme de Valentin”)
        - le niveau actuel et le suivant : “Level N --> N+1”
    - Centre chaque label horizontalement

---

### - addMarketHeader()
    (Vue “Marché”)
    Règles :
    - Affiche le titre “Marché” centré en haut de la fenêtre

---

### - addTradeTabs(Stage uiStage)
    (Vue “Marché”)
    Règles :
    - Ajoute 2 onglets texte :
        - “Acheter”
        - “Vendre”
    - Colore l’onglet actif plus foncé
    - Clic sur “Acheter” :
        - tradeMode = BUY
        - reconstruit l’UI
    - Clic sur “Vendre” :
        - tradeMode = SELL
        - reconstruit l’UI

---

### - addHouse()
    (Vue “Maison”)
    Règles :
    - Affiche l’image de la maison (farmhouse2)
    - Centre l’image dans la zone de contenu

---

### - addResources()
    (Vue “Maison”)
    Règles :
    - Ajoute :
        - une icône + label “Carottes”
        - une icône + label “Moulin”
    - Sert d’aperçu des éléments débloqués autour de la maison

---

### - addUpgradeButton(Stage uiStage)
    (Vue “Maison”)
    Règles :
    - Affiche un bouton “Améliorer” avec :
        - icône de pièce
        - coût actuel (getUpgradeCost())
    - Clic :
        - tente d’appeler upgrade()
        - si succès :
            - met à jour le prix affiché
            - affiche “Maison améliorée”
        - sinon :
            - affiche “Amélioration impossible”

---

### - upgrade()
    Règles :
    - Si gameState est null :
        - délègue simplement à super.upgrade()
    - Sinon :
        - vérifie l’argent disponible dans la grange
        - si pas assez : log “Pas assez de pièces” et retourne false
        - sinon :
            - retire le coût en MONEY
            - appelle super.upgrade()
            - si succès :
                - joue le son d’upgrade
                - augmente tous les prix de vente via multiplySellPrices()
            - retourne le résultat

---

### - multiplySellPrices()
    Règles :
    - Parcourt tous les prix de vente
    - Multiplie chaque prix par SELL_PRICE_MULTIPLIER_ON_UPGRADE (1.2)
    - Arrondit au supérieur (ceil)
    - Forçe un minimum de 1

---

### - initMarketTextures()
    Règles :
    - Charge (si nécessaire) les textures pour :
        - carte de trade
        - icônes blé, carotte, eau, graines, farine, pièces
    - Utilisées pour construire les cartes d’achat/vente

---

### - addTradeCards(Stage uiStage)
    (Vue “Marché”)
    Règles :
    - Calcule la taille des cartes en 2x2
    - Choisit les slots :
        - buySlots si mode BUY
        - sellSlots si mode SELL
    - Pour chaque slot éligible (niveau suffisant) :
        - appelle addSingleTradeCard()
        - passe locked = true si le niveau de la maison est insuffisant

---

### - addSingleTradeCard(...)
    Règles :
    - Crée une carte de trade complète :
        - fond de carte
        - nom de la ressource
        - icône de ressource
    - Si non verrouillée :
        - affiche quantité (ex : x10)
        - affiche prix en pièces
        - attache un même listener sur tous les éléments cliquables
            -> handleTrade(resourceType, quantityText, price, uiStage)
    - Si verrouillée :
        - baisse l’opacité de la carte et de l’icône
        - affiche “Niv. X” en bas

---

### - handleTrade(ResourceType type, String quantityText, int unitPrice, Stage uiStage)
    Règles :
    - Vérifie la présence du GameState et de la grange
    - Récupère la quantité à partir du texte (ex : “x10”)
    - Si tradeMode == BUY :
        - vérifie l’argent du joueur
        - vérifie la place dans la grange
        - si OK :
            - retire l’argent
            - ajoute la ressource
            - message “Achat : +X Nom”
    - Si tradeMode == SELL :
        - vérifie la quantité disponible dans la grange
        - calcule la quantité réellement vendue
        - vérifie la place pour l’argent (ResourceType.MONEY)
        - si OK :
            - retire la ressource
            - ajoute l’argent (si revenu > 0)
            - message “Vente : -X Nom”
    - Reconstruit l’UI et affiche un MessageOverlay avec le résultat

---

### - parseQuantity(String quantityText)
    Règles :
    - Extrait uniquement les chiffres du texte (ex : “x10” -> 10)
    - Retourne 0 si aucun chiffre ou parse impossible

---

### - centerLabelHorizontally(Label label, float y)
    Règles :
    - Calcul la largeur réelle du label (pack)
    - Le centre horizontalement dans la fenêtre
    - Applique la position Y donnée (avec un léger offset X pour le design)

---

### - centerUiRoot(Stage uiStage)
    Règles :
    - Centre l’UI de la FarmHouse dans le viewport du Stage

---

### - createSmallIcon(Texture texture)
    Règles :
    - Crée une Image à partir d’une texture
    - Fixe une hauteur constante (SMALL_ICON_HEIGHT)
    - Conserve le ratio largeur/hauteur d’origine
