# Mill – Plan de tests

Plan basé sur `docs/mill-doc.md`, focalisé sur l’état interne du moulin (hors UI Scene2D).

## Préconditions
- `Mill mill = new Mill(0,0,2,2,3,null);`
- Accès/reflection autorisé pour positionner `millingInProgress`, `timeRemainingHours`, `flourBatchPending`, `millingCompleted`.

## Scénarios

### 1. `setMillingTimeRemaining`
| Action | Attendu |
|--------|---------|
|`setMillingTimeRemaining(5f)`.|`timeRemainingHours` = 5 (valeur clampée à >=0).|

### 2. `update(float delta)`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|`millingInProgress=true`, `timeRemainingHours=0.5`.|`update(30f)` (30 secondes IRL = 0.5h IG).|`millingInProgress=false`, `millingCompleted=true`, `timeRemainingHours=0`.|

### 3. `hasCollectibleFlour()`
| Préparation | Attendu |
|-------------|---------|
|`millingCompleted=true`, `flourBatchPending>0`.|Retourne `true`.
|`millingCompleted=false` ou `flourBatchPending=0`.|Retourne `false`.

### 4. Upgrade (hérité de `ABuilding`)
| Action | Attendu |
|--------|---------|
|`upgrade()`.|Niveau +1 jusqu’au max, coût mis à jour (200 * level).|

## Critères
- Pas de dépendance aux textures/Stage.
- Les états internes après `update` sont vérifiés via accès réfléchis ou getters existants.
