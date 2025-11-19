# Classe : Field hérite de Building

## Qu'est-ce qu'elle représente ?
Un champ qui peut être sec, humide, arrosé, planté et prêt à récolter.

## Méthodes
### - canPlant(Plant plant)
    Règles :
    - retourne true si :
        - une plante est donnée en paramètre
        - le champ n'a pas déjà une plante
        - le champ est humide
        - le niveau d'eau est supérieur à 0
    - sinon false

### - plant(Plant plant)
    Règles :
    - Ne fait rien, si canPlant renvoie false
    - Sinon :
        - le champ fait pousser la plante donnée
        - le champ est considéré comme utilisé, son état change

### - water()
    Règles :
    - Arrose le champ s'il a besoin de plus de 0 d'eau
    - Change l'état du champ sur "humide"
    - Met à jour le label du bouton arrosé, et de l'interface
    - Retourne la quantité d'eau demandée par le champ

### - drainWater(float drainPerSecond, float delta)
    Règles :
    - On ne fait rien si :
        - La plante ne consomme pas d'eau ou que le champ n'a plus d'eau
    - Retirer l'eau/h du champ, valeur définit pour chaque plantes
    - Si le champ n'a plus d'eau :
        - On force le waterLevel à 0
        - On passe le champ en DRY
        - On reset le buffer
        - On met à jour le coût d'arrosage

### - updateGrowth(float delta)
    Règles :
    - Calcule si :
        - une plante est plantée
        - le champ est humide (state == WET)

    - Détermine le débit de consommation d’eau par seconde (drainRate) :
        - si le champ est humide, planté, et que la plante n’est pas encore mûre :
            - récupère la consommation d’eau par heure de la plante (getWaterConsumptionPerHour())
            - convertit cette valeur en consommation par seconde en fonction de SECONDS_PER_GAME_HOUR

    - Si le champ est humide, planté, et que le niveau d’eau est > 0 :
        - fait progresser la plante (currentPlant.update(delta))
        - met à jour la progression de croissance (growthProgress) avec getGrowthProgressRatio()

    - Si le champ est humide :
        - appelle drainWater(drainRate, delta) pour consommer l’eau correspondante sur ce delta de temps