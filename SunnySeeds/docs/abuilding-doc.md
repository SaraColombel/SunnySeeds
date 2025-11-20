## Classe abstraite ABuilding
Représente un bâtiment générique sur la carte : position, dimensions, niveau, coût d’amélioration et logique de sélection.  
Toutes les autres classes de bâtiment (Barn, Well, Mill, FarmHouse…) en héritent.

---

### - ABuilding(...)
    Règles :
    - Initialise le bâtiment avec :
        - un nom (name)
        - sa position sur la carte (x, y)
        - sa taille en tuiles (width, height)
        - un niveau maximum (maxLevel)
        - un coût d’amélioration initial (upgradeCost)
    - Définit :
        - level = 1
        - isSelected = false
        - id = identifiant unique incrémenté automatiquement

---

### - containsTile(int tileX, int tileY)
    Règles :
    - Retourne true si la tuile (tileX, tileY) appartient à la zone du bâtiment
    - Sinon false

---

### - setLevelAndUpgradeCost(int level, int upgradeCost)
    Règles :
    - Définit le niveau et le coût d’upgrade tout en les bornant :
        - level entre 1 et maxLevel
        - upgradeCost ≥ 0

---

### - select()
    Règles :
    - Bascule l’état de sélection :
        - true → false
        - false → true

---

### - upgrade()
    Règles :
    - Ne fait rien si le bâtiment est déjà niveau max
    - Sinon :
        - level++
        - upgradeCost augmente de 50 * level
    - Retourne true si l’amélioration est effectuée, sinon false

---

### - onClick()
    Règles :
    - Sélectionne / désélectionne le bâtiment
    - Prépare l’ouverture d’une UI (implémentée dans les classes filles)

---

### - renderUI(Stage uiStage)
    Règles :
    - Méthode abstraite utilisée par les bâtiments concrets pour afficher leur interface
    - La version de base ne fait rien

---
