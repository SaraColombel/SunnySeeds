# Plant – Plan de tests

Basé sur `docs/plant-doc.md`.

## Préconditions
- `Plant plant = new Plant("Test", 120f, 5, ResourceType.WHEAT, 20, ResourceType.WHEAT_SEED, 1, 4);`

## Scénarios

### 1. `update(float delta)`
| Action | Attendu |
|--------|---------|
|`update(60f)`.|Progression = 0.5, état passe de PLANTED à GROWING.|
|`update(120f)` supplémentaire.|Plante mature (`isMature()` true), état READY.|

### 2. `getGrowthProgressRatio()`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|`growthTime=120f`, `elapsed=30`.|`getGrowthProgressRatio()`.|Retourne 0.25.|

### 3. `setElapsedTime(float)`
| Action | Attendu |
|--------|---------|
|`setElapsedTime(999f)`.|Progression clampée à 1, état READY.|
|`setElapsedTime(-10f)`.|`elapsedTime=0`, état PLANTED.|

### 4. Getters
| Action | Attendu |
|--------|---------|
|`getYieldAmount()`, `getProduceType()`, etc.|Retourne les valeurs injectées au constructeur.|

## Critères
- Aucun besoin de dépendances externes ; tests purement déterministes.
