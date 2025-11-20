## Méthodes principales

### - GameState(GameScreen gameScreen)
    Règles :
    - Initialise toute la partie via init()
    - Sauvegarde la référence au GameScreen

### - init()
    Règles :
    - Crée tous les bâtiments (Barn, FarmHouse, Well, Mill)
    - Initialise les ressources de départ dans la grange
    - Crée les champs (Field[][]) et leur associe le GameState + leurs positions
    - Remplit le puits au maximum

### - setSfxVolume(float volume)
    Règles :
    - Définit le volume des effets sonores, borné entre 0 et 1

### - playBuySound(), playSellSound(), playUpgradeSound()
    Règles :
    - Joue le son correspondant via playSound si les assets sont disponibles

### - onHouseClosed(), onFieldWatered(), onFieldPlanted()
    Règles :
    - Relaye l’événement au GameScreen si présent

### - getBuildingAt(int tileX, int tileY)
    Règles :
    - Retourne quel bâtiment est situé sur la tuile donnée :
        - Barn, FarmHouse, Mill, Well ou l’un des champs
    - Retourne null si rien ne correspond

### - selectBuildingAt(int tileX, int tileY)
    Règles :
    - Si la tuile est celle des paramètres : annule la sélection
    - Sinon, sélectionne le bâtiment sur la tuile et appelle onClick()

### - clearSelectedBuilding()
    Règles :
    - Supprime la sélection du bâtiment courant

### - update(float delta)
    Règles :
    - Avance le temps de jeu selon le timeScale
    - Avance l’horloge du jeu (clockTime)
    - Met à jour le puits + le moulin
    - Met à jour la croissance de chaque champ

---

## Actions de gameplay

### - waterField(int col, int row)
    Règles :
    - Récupère le champ et l’eau disponible dans la grange
    - Appelle field.water() pour connaître l’eau réellement utilisée
    - Vérifie :
        - que la grange a assez d’eau
        - que le champ a vraiment besoin d’être arrosé
    - Retire l’eau de la grange
    - Joue le son d’arrosage
    - Notifie le GameScreen

### - plantOnField(int col, int row, Plant plant)
    Règles :
    - Vérifie que le champ et la plante sont valides
    - Vérifie canPlant()
    - Vérifie que la grange possède assez de pièces
    - Retire l’argent nécessaire
    - Plante via field.plant()
    - Notifie le GameScreen
    - Joue le son de plantation

### - harvestField(int col, int row)
    Règles :
    - Vérifie que le champ est récoltable
    - Vérifie que la grange peut stocker la récolte
    - Appelle field.harvest()
    - Stocke la récolte dans la grange
    - Joue le son de récolte (blé ou légumes)

---

## Gestion du temps

### - setTimeScale(float timeScale)
    Règles :
    - Définit la vitesse du jeu (accélération du temps)
    - Notifie le GameScreen du changement

### - getFormattedTime(), isDayTime(), getCurrentHour(), getCurrentMinute()
    Règles :
    - Calculent l’heure en jeu à partir de clockTime
    - Déterminent si c’est le jour ou la nuit

---

## Sauvegarde & Chargement

### - saveToFile()
    Règles :
    - Sauvegarde la partie dans "savegame.json"

### - saveToFile(String fileName)
    Règles :
    - Construit une structure SaveData via buildSaveData()
    - Sérialise en JSON
    - Écrit dans un fichier local
    - Retourne true si réussi

### - loadFromFile()
    Règles :
    - Charge "savegame.json"

### - loadFromFile(String fileName)
    Règles :
    - Vérifie que le fichier existe
    - Charge les données JSON
    - Applique les données au GameState via applySaveData()

### - buildSaveData()
    Règles :
    - Crée un objet SaveData avec :
        - temps de jeu, niveaux des bâtiments, eau du puits
        - ressources de la grange
        - tous les champs (via Field.toSaveData)
    - Retourne la structure complète de sauvegarde

### - applySaveData(SaveData data)
    Règles :
    - Recharge :
        - temps, timeScale
        - niveaux & coûts d’upgrade de chaque bâtiment
        - eau du puits
        - ressources de la grange
        - état de chaque champ
    - Recharge l’état du tutoriel si présent

### - playWellSound()
    Règles :
    - Joue le son du puits si disponible

---

## Tutoriel

### - isTutorialCompleted(), setTutorialCompleted(boolean)
    Règles :
    - Définit et lit l’état d’avancement du tutoriel
