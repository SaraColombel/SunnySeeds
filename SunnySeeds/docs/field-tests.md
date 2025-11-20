# Field – Plan de tests

Ce document décrit les scénarios de validation fonctionnelle de la classe `Field` en se basant entièrement sur la documentation `docs/field-doc.md`. Chaque test précise la préparation, l'action effectuée et les résultats attendus.

## Préconditions communes
- Les tests modifient un objet `Field` initialisé via `setContext(GameState,int,int)` afin que les callbacks (eau, plantation, UI) puissent s'appuyer sur un `GameState` factice.
- Sauf mention contraire, `MAX_WATER` désigne la capacité maximale du champ et `waterLevel` le niveau actuel.
- Pour les plantes, on utilise des doubles :
  - `plantHumide` : une plante compatible, non mature, qui consomme de l'eau (> 0) et peut être récoltée après progression.
  - `plantSansConso` : une plante dont `getWaterConsumptionPerHour()` retourne 0.

## Tests fonctionnels

### 1. `canPlant(Plant plant)`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|1.1|Champ humide, `waterLevel > 0`, aucune plante.|Appeler `canPlant(plantHumide)`.|Retourne `true`.|
|1.2|Champ sec (`state = DRY`).|`canPlant(plantHumide)`.|`false` car champ non humide.|
|1.3|Champ humide mais `waterLevel = 0`.|`canPlant(plantHumide)`.|`false` car pas d'eau disponible.|
|1.4|Champ humide avec plante déjà présente.|`canPlant(nouvelle plante)`.|`false` car champ déjà planté.|
|1.5|Champ humide avec `plant = null`.|`canPlant(null)`.|`false` (paramètre manquant).|

### 2. `plant(Plant plant)`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|2.1|Conditions valides de 1.1.|`plant(plantHumide)`.|Le champ référence `plantHumide`, l'état passe à `PLANTED`, la progression reset.|
|2.2|Champ sec.|`plant(plantHumide)`.|Aucune modification (méthode quitte car `canPlant` false).|
|2.3|Paramètre `null`.|`plant(null)`.|Aucun changement.|

### 3. `water()`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|3.1|`waterLevel < MAX_WATER`, champ sec.|`water()`.|Retourne l'eau manquante, `waterLevel = MAX_WATER`, état devient `WET`, labels rafraîchis.|
|3.2|`waterLevel = MAX_WATER`.|`water()`.|Retourne 0, état inchangé, pas de mise à jour inutile.|

### 4. `drainWater(float drainPerSecond, float delta)`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|4.1|Champ planté, `waterLevel > 0`, `drainPerSecond > 0`.|`drainWater(drainPerSecond, delta)`.|`waterLevel` réduit de `drainPerSecond * delta`; si >0 reste humide.|
|4.2|Même setup mais résultat négatif.|Choisir `delta` pour vider l'eau.|`waterLevel` forcé à 0, état passe `DRY`, buffer reset, coût d'arrosage mis à jour.|
|4.3|`drainPerSecond = 0` ou aucune plante.|`drainWater(0, delta)`.|Aucun effet (condition de sortie).|

### 5. `updateGrowth(float delta)`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|5.1|Champ non planté.|`updateGrowth(delta)`.|Quitte rapidement, pas de drain ni progression.|
|5.2|Champ planté, humide, `plantHumide` non mûre, `waterLevel > 0`.|`updateGrowth(delta)`.|`plantHumide.update(delta)` appelé, `growthProgress` augmente, `drainWater` invoqué avec débit converti depuis l'heure vers la seconde.|
|5.3|Même conditions mais `waterLevel = 0`.|`updateGrowth(delta)`.|Pas de progression, pas de `drainWater` puisque l'eau est épuisée, état devient sec via `drainWater`.|
|5.4|Plante mature (`canHarvest` true).|`updateGrowth(delta)`.|La progression reste au max, l'état reste `PLANTED`, seule la consommation d'eau peut continuer jusqu'à 0.|

### 6. `canHarvest()`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|6.1|Champ planté, plante mûre.|`canHarvest()`.|Retourne `true`.|
|6.2|Champ planté mais plante non mûre.|`canHarvest()`.|`false`.|
|6.3|Champ vide ou état ≠ `PLANTED`.|`canHarvest()`.|`false`.|

### 7. `harvest()`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|7.1|Conditions de 6.1 avec plante qui produit `ResourceType.WHEAT`, rendement `yield`.|`harvest()`.|Retourne `ResourceStack(WHEAT, yield)`, champ redevient `EMPTY`, plante supprimée, progression reset.|
|7.2|Contexte non récoltable.|`harvest()`.|Retourne `null`, champ inchangé.|

### 8. `createPlant(ResourceType type)`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|8.1|Type `WHEAT`.|`createPlant(WHEAT)`.|Retourne une instance de `Wheat` initialisée.| 
|8.2|Type `CARROT`.|`createPlant(CARROT)`.|Retourne `Carrot`.| 
|8.3|Type non géré.|`createPlant(OTHER)`.|Retourne `null`.|

### 9. UI (`renderUI`, `addStateSpecificContent`, etc.)
Tests recommandés en mode intégration visuelle :
- Champ sec : `renderUI` doit afficher la carte de champ sec, le bouton d'arrosage et l'état "Sec".
- Champ humide : vérifier la présence des lignes de cultures (`buildWetUI`) avec verrouillage des carottes si maison < niveau 2.
- Champ planté : `buildPlantedUI` affiche progression, bouton récolter si `canHarvest()` true.
- `addUpgradeButton` : simuler un clic sans assez de pièces → message d'erreur, aucun upgrade.
- `addCloseButton` : clic ferme la fenêtre et appelle `gameState.clearSelectedBuilding()`.

### 10. Fonctions utilitaires
| Fonction | Test |
|----------|------|
|`refreshWaterLabel`|Modifie `waterLevel`, appeler la méthode, vérifier que le label affiche `waterLevel/MAX_WATER`.
|`refreshWaterButtonCost`|Forcer `waterLevel`, appeler, vérifier texte = eau manquante.
|`centerLabelHorizontally`|Donner un label de largeur connue, vérifier sa position X relative au background.
|`createSmallIcon`|Fournir texture rectangulaire, vérifier que la hauteur = `SMALL_ICON_HEIGHT` et que le ratio largeur/hauteur est conservé.
|`buildWetUI` + `addCropRow`|Pour une plante verrouillée, s'assurer que le bouton est grisé; une fois débloquée, cliquer doit appeler `plant` sur la culture correspondante.

## Critères de réussite
- Chaque test qui modifie l'état (eau, plante, UI) doit être vérifié via assertions ou inspection des propriétés publiques exposées.
- Les scénarios doivent couvrir tous les changements d'état décrits dans `field-doc.md` : sec → humide → planté → récolté.
- Les interactions UI critiques (arrosage, plantation, upgrade, fermeture) doivent être validées sur scène `Stage` instrumentée.

