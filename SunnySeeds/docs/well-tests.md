# Well – Plan de tests

Plan dérivé de `docs/well-doc.md` pour la logique de stockage et de recharge.

## Préconditions
- `Well well = new Well(0,0,2,2,120,2.5,3,null);`
- `Barn barn = new Barn(0,0,4,3,4);`

## Scénarios

### 1. `setCurrentWater` / `getFillRatio`
| Action | Attendu |
|--------|---------|
|`setCurrentWater(150)`.|Valeur clampée à `maxWater` (120), ratio = 1.|
|`setCurrentWater(-10)`.|Valeur clampée à 0, ratio = 0.|

### 2. `drawWater(int)`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|`currentWater=80`.|`drawWater(30)`.|Retourne 30, `currentWater=50`.
|`drawWater(999)`.|Retourne 50 (reste du puits), `currentWater=0`.|

### 3. `collectWater(Barn, int)`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|Barn eau=0, capacité suffisante, `currentWater=120`.|`collectWater(barn, 150)`.|Retourne 120, Barn eau=120, puits=0.
|Barn déjà plein.|`collectWater(barn, 10)`.|Retourne 0, puits inchangé.|

### 4. `refill(float delta)`
| Préparation | Action | Attendu |
|-------------|--------|---------|
|`currentWater=0`, `refillRate=2.5`.|`refill(1f)`.|Ajoute 2 unités (reste 0.5 dans l'accumulateur).
|`refill` consécutifs jusqu’à atteindre max.|`currentWater` ne dépasse pas `maxWater`.|

## Critères
- Pas d’UI ; tests se concentrent sur l’état interne (`currentWater`, stockage Barn).
