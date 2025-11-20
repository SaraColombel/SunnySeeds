# Barn – Plan de tests

Plan de validation basé sur `docs/barn-doc.md`.

## Préconditions
- Utiliser une instance `Barn` standard : `new Barn(0,0,4,3,4)` (niveau 1, capacité calculée par défaut).
- Les capacités initiales (niveau 1) valent : MONEY=500, WATER=200, autres ressources=100.

## Scénarios

### 1. `canStore(ResourceStack)`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|1.1|Barn vide.|`canStore(null)` et `canStore(ResourceStack(type,0))`.|Retourne `false` (pile invalide).|
|1.2|Barn vide.|`canStore(stack WHEAT, amount=100)`.|`true` (capacité suffisante).|
|1.3|Barn vide.|`canStore(stack WHEAT, amount=101)`.|`false` (dépasse capacité).|
|1.4|Barn contenant déjà 60 blés.|`canStore(stack WHEAT, amount=50)`.|`false` car 60+50>100.|

### 2. `store(ResourceStack)`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|2.1|Barn vide.|`store(stack WHEAT,60)`.|Quantité de blé = 60.|
|2.2|Suite 2.1.|`store(stack WHEAT,50)`.|Quantité inchangée (110 dépasse capacité).|

### 3. `remove(ResourceType,int)`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|3.1|Barn avec 80 blés.|`remove(WHEAT,30)`.|Quantité = 50.|
|3.2|Suite 3.1.|`remove(WHEAT,999)`.|Quantité = 0 (ne passe pas sous zéro).|
|3.3|Barn quelconque.|`remove(WHEAT,0)`.|Aucun effet.|

### 4. `setQuantity(ResourceType,int)`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|4.1|Barn vide.|`setQuantity(WATER,999)`.|Quantité clampée à capacité (200).|
|4.2|Barn vide.|`setQuantity(WATER,-50)`.|Quantité = 0.|

### 5. `isFull(ResourceType)`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|5.1|Quantité eau = capacité.|`isFull(WATER)`.|`true`.|
|5.2|Quantité eau < capacité.|`isFull(WATER)`.|`false`.|

### 6. `upgrade()`
| # | Préparation | Action | Attendu |
|---|-------------|--------|---------|
|6.1|Barn niveau 1.|`upgrade()`.|Retourne `true`, `level=2`, capacités recalculées (`WATER` passe de 200 à 500, `WHEAT` de 100 à 200, etc.).|
|6.2|Barn au niveau max.|`upgrade()`.|Retourne `false`, capacités inchangées.|

### 7. Accessoires
| Fonction | Test |
|----------|------|
|`getQuantity/getMaxCapacity`|Vérifier qu’ils reflètent l’état interne après les scénarios précédents.|

## Critères
- Tous les scénarios ci-dessus doivent être couverts par des tests JUnit (`BarnTest`).
- Les tests doivent manipuler directement `Barn` sans dépendre de l’UI (pas de `Stage`).
