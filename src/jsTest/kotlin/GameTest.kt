import kotlin.test.Test
import kotlin.test.assertEquals

class GameTest {
    @Test
    fun thingsShouldWork() {
        val grid = Grid(25, 25)
        assertEquals(grid.cellsByColumn.size, 25)
        assertEquals(grid.cellsByColumn[0].size, 25)
    }
}