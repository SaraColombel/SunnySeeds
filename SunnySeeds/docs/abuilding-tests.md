# ABuilding – Plan de tests

Plan de validation fonctionnelle pour la classe abstraite `ABuilding`, basé sur `docs/abuilding-doc.md`.

## Préconditions
- Utiliser une classe factice `TestBuilding` qui étend `ABuilding` et expose des accesseurs pour l’état interne (niveau, coût, sélection).
- Sauf mention contraire, le bâtiment a : `name="Test"`, position `(10,5)`, taille `(3x2)`, `maxLevel=4`, `upgradeCost=100`.

## Scénarios

### 1. `containsTile`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|1.1|`TestBuilding` positionné en `(10,5)` taille `3x2`.|`containsTile(10,5)` et `containsTile(12,6)`.|Retourne `true` (tuiles couvertes).|
|1.2|Même building.|`containsTile(13,5)` ; `containsTile(9,5)`.|Retourne `false` (en dehors de la zone).|

### 2. `setLevelAndUpgradeCost`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|2.1|Niveau max = 4.|`setLevelAndUpgradeCost(3, 250)`.|`level=3`, `upgradeCost=250`.|
|2.2|Même building.|`setLevelAndUpgradeCost(5, -10)`.|`level` borné à `maxLevel` (=4), `upgradeCost` borné à `0`.|
|2.3|Même building.|`setLevelAndUpgradeCost(0, 10)`.|`level` remonte à `1`.|

### 3. `select` / `onClick`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|3.1|Building nouvellement créé (`isSelected=false`).|`select()`.|`isSelected=true`.
|3.2|Après 3.1.|`select()`.|`isSelected=false` (toggle).
|3.3|`onClick()` appelé 2 fois.|L’état de sélection alterne à chaque clic (`false→true→false`).|

### 4. `upgrade`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|4.1|`level=1`, `upgradeCost=100`.|`upgrade()`.|Retourne `true`, `level=2`, `upgradeCost = 100 + 50*2`.
|4.2|Appliquer `setLevelAndUpgradeCost(maxLevel, 200)`.|`upgrade()`.|Retourne `false`, `level` inchangé.

### 5. Accesseurs / Getters
Valider que `getName`, `getLevel`, `getUpgradeCost`, `getTileX/Y`, `getTileWidth/Height`, `getMaxLevel`, `getId` reflètent les valeurs fournies ou mises à jour lors des scénarios précédents.

## Critères de réussite
- Tous les scénarios doivent être couverts par des tests unitaires JUnit 5 dans `core/src/test/java/com/valsara/sunnyseeds/entities`.
- Les tests ne doivent pas dépendre des sous-classes concrètes existantes ; utiliser un doublon minimal pour vérifier la logique d’`ABuilding` uniquement.
