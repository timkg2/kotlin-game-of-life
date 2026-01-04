import kotlinx.browser.window
import web.dom.document
import react.*
import react.Props
import react.create
import react.dom.client.createRoot
import react.dom.events.MouseEventHandler
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.table
import react.dom.html.ReactHTML.tbody
import react.dom.html.ReactHTML.td
import react.dom.html.ReactHTML.tr
import web.cssom.ClassName
import web.html.HTMLButtonElement


val gridWidth: Int = 25
val gridHeight: Int = 25
val grid = Grid(gridWidth, gridHeight)

external interface AppProps: Props {
    val grid: Grid
}
val App = FC<AppProps> { props ->
    var isStopped by useState(true)

    var intervalIdRef: RefObject<Int> = useRef(-1)
    var startInterval = useCallback(
        dependencies = emptyArray(),
        callback = {
            intervalIdRef.current = window.setInterval({
                grid.runIteration()
            }, 500)
            isStopped = false
        }
    )
    var stopInterval = useCallback(
        dependencies = emptyArray(),
        callback = {
            window.clearInterval(intervalIdRef.current!!.toInt())
            intervalIdRef.current = null
            isStopped = true
        }
    )

    button {
        onClick = {
            grid.runIteration()
        }
        +"Step"
    }

    button {
        onClick = startInterval as MouseEventHandler<HTMLButtonElement>?
        disabled = !isStopped
        +"Run"
    }

    button {
        onClick = stopInterval as MouseEventHandler<HTMLButtonElement>?
        disabled = isStopped
        +"Stop"
    }

    table {
        tbody {
            for (y in 0..<grid.height) {
                tr {
                    key = "row-${y}"
                    for (x in 0..<grid.width) {
                        CellComponent {
                            key = "cell-${x}-${y}"
                            cell = grid.getCellAt(x, y)
                        }
                    }
                }
            }
        }
    }
}

external interface ICellProps: Props {
    var cell: Cell
}
val CellComponent = FC<ICellProps> { props ->
    var (isAlive, setIsAlive) = useState(props.cell.isAlive)
    props.cell.subscribe { alive -> setIsAlive(alive) }

    td {
        className = ClassName(
            if (isAlive) "alive" else ""
        )
        onClick = {
            props.cell.isAlive = !props.cell.isAlive
        }
    }
}

fun main() {
    val root = document.createElement("div")
    root.setAttribute("id", "root")
    document.body.appendChild(root)
    createRoot(root).render(App.create())
}
