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
    var isAlive: Boolean = false
    var willSurvive: Boolean = false
    var neighbours: List<Cell> = listOf()

    fun queueUpdate() {
        if (neighbours.filter { n -> n.isAlive }.size in 2..3) {
            willSurvive = true
        } else {
            willSurvive = false
        }
    }

    fun applyUpdate() {
        this.isAlive = willSurvive
    }
}

class Grid(width: Int, height: Int) {
    val width: Int = width
    val height: Int = height

    var cellsByColumn = mutableListOf<MutableList<Cell>>()

    init {
        // first pass - initialize Cell instances
        for (x in 0..width) {
            cellsByColumn[x] = mutableListOf()

            for (y in 0..height) {
                cellsByColumn[x][y] = Cell(Coordinates(x, y))
            }
        }
        // second pass - let Cells know about their neighbours
        for (x in 0..width) {
            for (y in 0..height) {
                cellsByColumn[x][y].neighbours = getNeighboursFor(cellsByColumn[x][y].coordinates)
            }
        }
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