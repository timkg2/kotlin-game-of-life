import kotlin.properties.Delegates

data class Coordinates (val x: Int, val y: Int) {
    fun northWest(): Coordinates { return Coordinates(x-1, y-1) }
    fun north(): Coordinates { return Coordinates(x, y-1) }
    fun northEast(): Coordinates { return Coordinates(x+1, y-1) }
    fun west(): Coordinates { return Coordinates(x-1, y) }
    fun east(): Coordinates { return Coordinates(x+1, y) }
    fun southWest(): Coordinates { return Coordinates(x-1, y+1) }
    fun south(): Coordinates { return Coordinates(x, y+1) }
    fun southEast(): Coordinates { return Coordinates(x+1, y+1) }
}

class Cell(coordinates: Coordinates) {
    val coordinates = coordinates
    var isAlive: Boolean by Delegates.observable(false) {
        property, oldValue, newValue -> listeners.forEach { l -> l(newValue) }
    }
    var willSurvive: Boolean = false
    var neighbours: List<Cell> = listOf()

    var listeners: MutableList<(isAlive: Boolean) -> Unit> = mutableListOf()

    fun subscribe(listener: (isAlive: Boolean) -> Unit) {
        listeners.add(listener)
    }

    fun queueUpdate() {
        val numActiveNeighbours = neighbours.filter { n -> n.isAlive }.size

        if (!isAlive && numActiveNeighbours === 3) {
            // An inactive cell becomes active when it has 3 active neighbours
            willSurvive = true
            return
        }

        if (isAlive && numActiveNeighbours in 2..3) {
            // An active cell stays active when it has 2 or 3 active neighbours
            willSurvive = true
            return
        }

        // In all other cases, a cell becomes inactive
        willSurvive = false
    }

    fun applyUpdate() {
        this.isAlive = willSurvive
    }
}

class Grid(width: Int, height: Int) {
    val width: Int = width
    val height: Int = height

    var cellsByColumn: Array<Array<Cell>> = Array(width) { x ->
        Array<Cell>(height, { y ->
            Cell(Coordinates(x, y))
        })}

    init {
        // let Cells know about their neighbours
        for (x in 0..<width) {
            for (y in 0..<height) {
                cellsByColumn[x][y].neighbours = getNeighboursFor(cellsByColumn[x][y].coordinates)
            }
        }
    }

    fun runIteration() {
        // first pass - check what will happen to every cell given current layout
        for (x in 0..<width) {
            for (y in 0..<height) {
                cellsByColumn[x][y].queueUpdate()
            }
        }

        // second pass - apply updates
        for (x in 0..<width) {
            for (y in 0..<height) {
                cellsByColumn[x][y].applyUpdate()
            }
        }
    }

    fun getCellAt(x: Int, y: Int): Cell {
        return getCellAt(Coordinates(x, y))
    }
    fun getCellAt(c: Coordinates): Cell {
        require(isInBounds(c))
        return cellsByColumn[c.x][c.y]
    }

    fun isInBounds(c: Coordinates): Boolean {
        return (c.x in 0..<width && c.y in 0..<height)
    }

    fun getNeighboursFor(c: Coordinates): List<Cell> {
        return listOf(
            c.northWest(), c.north(), c.northEast(),
            c.west(), c.east(),
            c.southWest(), c.south(), c.southEast()
        ).filter { c -> isInBounds(c) }.map { c -> getCellAt(c) }
    }

}
