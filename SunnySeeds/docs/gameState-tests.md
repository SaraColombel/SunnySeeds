# GameState – Plan de tests

Plan dérivé de `docs/gameState-doc.md`, centré sur la logique pure (sans I/O LibGDX).

## Préconditions
- Instancier `GameState state = new GameState(null);`
- Accéder au barn via `state.getBarn()` et aux champs via `state.getFields()`.
- Utiliser des plantes factices (`new Plant(...)`) pour contrôler les coûts/rendements.

## Scénarios

### 1. `waterField(int col, int row)`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|Barn dispose d’au moins 100 unités d’eau (via `setQuantity`). Champ (0,0) sec.|`waterField(0,0)`.|Le champ passe en état WET avec `waterLevel = MAX_WATER`; le barn perd la quantité correspondante.|

### 2. `plantOnField(int col, int row, Plant plant)`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|Champ (0,0) vient d’être arrosé, barn possède l’argent nécessaire.|`plantOnField(0,0, plant)`.|La plante est assignée au champ, la progression est réinitialisée et le coût en pièces est retiré du barn.|

### 3. `harvestField(int col, int row)`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|Champ planté avec une plante arrivée à maturité (forcer `plant.setElapsedTime`).|`harvestField(0,0)`.|Retourne la récolte dans la grange (quantité += rendement) et remet le champ en `EMPTY` sans plante.|

### 4. `setTimeScale(float)`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|`state.getTimeScale()` initial vaut 1.|`setTimeScale(-2f)`.|`getTimeScale()` clampé à 0 (pas de valeurs négatives).|

## Critères
- Les tests n’interagissent pas avec LibGDX (Gdx.files, Stage…)
- Les assertions vérifient à la fois l’état du barn (quantités) et des champs.
