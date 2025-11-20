## Classe Plant
Représente une plante générique : temps de pousse, rendement, type de ressource produite, consommation d’eau, coût de plantation et état de croissance.

### - Plant(...)
    Règles :
    - Initialise une plante avec :
        - son nom (name)
        - son temps de croissance total (growthTime)
        - son rendement en récolte (yieldAmount)
        - le type de ressource produite (produceType)
        - la consommation d’eau par heure (waterConsumptionPerHour)
        - le type de graine utilisé (seedType)
        - le coût en graines pour planter (plantingSeedCost)
        - le coût en pièces pour planter (plantingMoneyCost)
    - Positionne la plante à l’état initial :
        - elapsedTime = 0
        - state = PLANTED

---

### - update(float delta)
    Règles :
    - Ne fait rien si la plante est déjà mature (isMature() == true)
    - Sinon :
        - augmente le temps écoulé : elapsedTime += delta
        - met à jour l’état visuel / logique via updateState()

### - updateState()
    Règles :
    - Calcule le ratio de croissance (getGrowthProgressRatio())
    - Met à jour l’état (state) :
        - ratio ≥ 1.0 → READY (prête à être récoltée)
        - 0.5 ≤ ratio < 1.0 → GROWING (en croissance)
        - ratio < 0.5 → PLANTED (tout juste plantée / début de pousse)

### - isMature()
    Règles :
    - Retourne true si le temps écoulé (elapsedTime) a atteint ou dépassé growthTime
    - Sinon false

### - getGrowthProgressRatio()
    Règles :
    - Si growthTime ≤ 0 :
        - retourne 1.0 (considérée comme instantanément mature)
    - Sinon :
        - retourne elapsedTime / growthTime, borné entre 0.0 et 1.0

### - setElapsedTime(float newElapsedTime)
    Règles :
    - Met à jour elapsedTime avec des bornes :
        - jamais en dessous de 0
        - jamais au-dessus de growthTime (si > 0)
    - Appelle updateState() pour recalculer l’état (PLANTED / GROWING / READY)
