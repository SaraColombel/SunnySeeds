# SunnySeeds

A [libGDX](https://libgdx.com/) project generated with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff).

This project was generated with a template including simple application launchers and an `ApplicationAdapter` extension that draws libGDX logo.

## Platforms

- `core`: Main module with the application logic shared by all platforms.
- `lwjgl3`: Primary desktop platform using LWJGL3; was called 'desktop' in older docs.

## Gradle

This project uses [Gradle](https://gradle.org/) to manage dependencies.
The Gradle wrapper was included, so you can run Gradle tasks using `gradlew.bat` or `./gradlew` commands.
Useful Gradle tasks and flags:

- `--continue`: when using this flag, errors will not stop the tasks from running.
- `--daemon`: thanks to this flag, Gradle daemon will be used to run chosen tasks.
- `--offline`: when using this flag, cached dependency archives will be used.
- `--refresh-dependencies`: this flag forces validation of all dependencies. Useful for snapshot versions.
- `build`: builds sources and archives of every project.
- `cleanEclipse`: removes Eclipse project data.
- `cleanIdea`: removes IntelliJ project data.
- `clean`: removes `build` folders, which store compiled classes and built archives.
- `eclipse`: generates Eclipse project data.
- `idea`: generates IntelliJ project data.
- `lwjgl3:jar`: builds application's runnable jar, which can be found at `lwjgl3/build/libs`.
- `lwjgl3:run`: starts the application.
- `test`: runs unit tests (if any).

Note that most tasks that are not specific to a single project can be run with `name:` prefix, where the `name` should be replaced with the ID of a specific project.
For example, `core:clean` removes `build` folder only from the `core` project.


## UML SunnySeeds
```mermaid
classDiagram
    direction LR

    namespace "com.valsara.sunnyseeds.entities" {
        class IInspectable {
            <<interface>>
            +onClick()
            +renderUI(Stage)
        }

        class ABuilding {
            <<abstract>>
            -int id
            -String name
            -int x
            -int y
            -int width
            -int height
            #int upgradeCost
            #int level
            -boolean isSelected
            -int maxLevel
            +containsTile(int tileX, int tileY): boolean
            +select()
            +upgrade(): boolean
            +onClick()
            +renderUI(Stage)
        }

        class Barn {
            -Map<ResourceType,Integer> storedResources
            -Map<ResourceType,Integer> maxCapacities
            -GameState gameState
            +getQuantity(ResourceType): int
            +canStore(ResourceStack): boolean
            +store(ResourceStack)
            +remove(ResourceType,int)
            +setQuantity(ResourceType,int)
            +getMaxCapacity(ResourceType): int
            +upgrade(): boolean
            +renderUI(Stage)
        }

        class FarmHouse {
            -Map<ResourceType,Integer> buyPrices
            -Map<ResourceType,Integer> sellPrices
            -GameState gameState
            +getBuyPrice(ResourceType): int
            +getSellPrice(ResourceType): int
            +canBuy(ResourceType,int,ResourceStack,Barn): boolean
            +buy(ResourceType,int,Barn): int
            +canSell(ResourceType,int,Barn): boolean
            +sell(ResourceType,int,Barn): int
            +onClick()
            +renderUI(Stage)
        }

        class Field {
            -Plant currentPlant
            -float waterConsumptionBuffer
            -double growthProgress
            -int waterLevel
            -CultivationState cultivationState
            -FieldState state
            -FarmHouse farmHouse
            -GameState gameState
            +canPlant(Plant): boolean
            +plant(Plant)
            +water(): int
            +updateGrowth(float)
            +canHarvest(): boolean
            +harvest(): ResourceStack
            +setContext(GameState,int,int)
            +renderUI(Stage)
        }

        class Mill {
            -int wheatCostPerFlour
            -int flourProduced
            -int millingDurationHours
            -GameState gameState
            -boolean millingInProgress
            -boolean millingCompleted
            -int flourBatchPending
            -float timeRemainingHours
            +setMillingTimeRemaining(float)
            +hasCollectibleFlour(): boolean
            +update(float)
            +renderUI(Stage)
        }

        class Well {
            -int currentWater
            -int maxWater
            -double refillRate
            -double refillAccumulator
            -GameState gameState
            +setCurrentWater(int)
            +getCurrentWater(): int
            +getMaxWater(): int
            +drawWater(int): int
            +collectWater(Barn,int): int
            +refill(float)
            +update(float)
            +renderUI(Stage)
        }

        class Plant {
            -String name
            -float growthTime
            -int yieldAmount
            -ResourceType produceType
            -float elapsedTime
            -PlantState state
            -int waterConsumptionPerHour
            -ResourceType seedType
            -int plantingSeedCost
            -int plantingMoneyCost
            +update(float)
            +isMature(): boolean
            +getGrowthProgressRatio(): float
            +setElapsedTime(float)
        }

        class Wheat
        class Carrot

        class ResourceStack {
            -ResourceType type
            -int amount
            +getType(): ResourceType
            +getAmount(): int
            +add(int)
            +remove(int)
            +merge(ResourceStack): boolean
        }

        class ResourceType {
            <<enum>>
            WHEAT
            WHEAT_SEED
            CARROT
            CARROT_SEED
            FLOUR
            WATER
            MONEY
        }

        class FieldState {
            <<enum>>
            DRY
            WET
        }

        class CultivationState {
            <<enum>>
            FALLOW
            PLANTED
            EMPTY
        }

        class PlantState {
            <<enum>>
            PLANTED
            GROWING
            READY
        }
    }

    namespace "com.valsara.sunnyseeds.logic" {
        class GameState {
            -Barn barn
            -FarmHouse farmHouse
            -Well well
            -Mill mill
            -Field[][] fields
            -Assets assets
            -GameScreen gameScreen
            -float gameTime
            -float clockTime
            -float timeScale
            -boolean tutorialCompleted
            +getBarn(): Barn
            +getFarmHouse(): FarmHouse
            +getWell(): Well
            +getMill(): Mill
            +getFields(): Field[][]
            +waterField(int,int)
            +plantOnField(int,int,Plant)
            +harvestField(int,int)
            +setTimeScale(float)
            +getTimeScale(): float
            +saveToFile(): boolean
            +loadFromFile(): boolean
        }

        class GameScreen {
            -Assets assets
            -SpriteBatch batch
            -OrthographicCamera camera
            -GameState gameState
            -Stage uiStage
            -HUD hud
            -IntroDialog introDialog
            +render(float)
            +show()
            +resize(int,int)
            +handleInput()
        }

        class MenuScreen
    }

    namespace "com.valsara.sunnyseeds" {
        class Main
        class Assets
        class Constants
        class HUD {
            +Stage stage
            -Viewport viewport
            -GameState gameState
            +update(int,int,int,int,String)
            +resize(int,int)
        }
    }

    namespace "com.valsara.sunnyseeds.ui" {
        class MessageOverlay {
            <<utility>>
            +static show(Stage,String,boolean,BitmapFont)
        }
    }

    namespace "com.valsara.sunnyseeds.map" {
        class TileMap
        class TileType
    }

    %% ========= HERITAGE =========
    IInspectable <|.. ABuilding
    ABuilding <|-- Barn
    ABuilding <|-- FarmHouse
    ABuilding <|-- Field
    ABuilding <|-- Mill
    ABuilding <|-- Well
    Plant <|-- Wheat
    Plant <|-- Carrot

    %% ========= COMPOSITIONS =========
    GameState *-- Barn
    GameState *-- FarmHouse
    GameState *-- Well
    GameState *-- Mill
    GameState *-- Field
    Field *-- Plant
    Barn *-- ResourceStack

    %% ========= ASSOCS / DÉPENDANCES =========
    ResourceStack --> ResourceType
    Plant --> ResourceType
    Field ..> MessageOverlay
    FarmHouse ..> Barn
    FarmHouse ..> ResourceStack
    FarmHouse ..> MessageOverlay
    Barn ..> MessageOverlay
    Well ..> Barn
    Well ..> MessageOverlay
    Mill ..> GameState
    Mill ..> MessageOverlay
    Field ..> GameState
    Barn ..> GameState
    FarmHouse ..> GameState
    Well ..> GameState
    HUD ..> GameState
    HUD ..> MessageOverlay
    GameScreen *-- GameState
    GameScreen *-- HUD
    GameScreen o-- Stage

