# FarmHouse – Plan de tests

Plan dérivé de `docs/farmhouse-doc.md` focalisé sur la logique d'achat/vente.

## Préconditions
- Utiliser `FarmHouse house = new FarmHouse(0,0,3,3,3,null);`
- `Barn barn = new Barn(0,0,4,3,4);` pour stocker les ressources pendant les tests.
- `ResourceStack playerMoney = new ResourceStack(ResourceType.MONEY, montant);` pour simuler l'argent du joueur.

## Scénarios

### 1. Prix unitaires
| # | Action | Attendu |
|---|--------|---------|
|1.1|`getBuyPrice(WHEAT_SEED)`.|Retourne 10 (prix par défaut).|
|1.2|`getBuyPrice(ResourceType.CARROT)`.|Retourne -1 (non achetable).|
|1.3|`getSellPrice(ResourceType.FLOUR)`.|Retourne 33.|
|1.4|`getSellPrice(ResourceType.WATER)`.|Retourne 0 (non vendable).|

### 2. Coûts/recettes totaux
| # | Action | Attendu |
|---|--------|---------|
|2.1|`getPurchaseCost(WHEAT_SEED, 5)`.|Retourne 50.|
|2.2|`getPurchaseCost(WHEAT_SEED, -1)`.|Retourne -1.|
|2.3|`getSaleRevenue(FLOUR, 2)`.|Retourne 66.| 
|2.4|`getSaleRevenue(WATER, 5)`.|Retourne 0.

### 3. `canBuy`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|Barn vide, `playerMoney`=100.|`canBuy(WHEAT_SEED, 5, playerMoney, barn)`.|`true` (assez d'argent + place).|
|Barn plein (setQuantity à capacité).|`canBuy(WHEAT_SEED, 5, playerMoney, barn)`.|`false` (plus de place).|
|`playerMoney` insuffisant.|`canBuy(WHEAT_SEED, 5, money=20, barn)`.|`false`.| 

### 4. `canSell`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|Barn contient 20 blés.|`canSell(WHEAT, 10, barn)`.|`true`.
|Barn contient 5 blés.|`canSell(WHEAT, 10, barn)`.|`false` (quantité insuffisante).|
|Ressource non vendable.|`canSell(WATER, 5, barn)`.|`false`.

### 5. `buy`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|Barn vide.|`buy(WHEAT_SEED, 10, barn)`.|Retourne 100, quantité de graines += 10.
|Barn saturé.|`buy(WHEAT_SEED, 1000, barn)`.|Retourne -1, stock inchangé.

### 6. `sell`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|Barn contient 15 blés.|`sell(WHEAT, 10, barn)`.|Retourne 150, stock blé = 5.
|Barn vide.|`sell(WHEAT, 5, barn)`.|Retourne 0, stock inchangé.

## Critères
- Chaque scénario ci-dessus doit être couvert via des tests JUnit (`FarmHouseTest`) dans `core/src/test/java/...`.
- Les tests doivent manipuler uniquement la logique de trading (pas d'UI `Stage`).
