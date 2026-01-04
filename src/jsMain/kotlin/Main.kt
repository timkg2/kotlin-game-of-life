import kotlinx.browser.window
import web.dom.document
import react.FC
import react.create
import react.dom.client.createRoot
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.table
import react.dom.html.ReactHTML.tbody
import react.dom.html.ReactHTML.td
import react.dom.html.ReactHTML.tr


val gridWidth: Int = 25
val gridHeight: Int = 25
val grid = Grid(gridWidth, gridHeight)

val App = FC {
    div {
        +"Hello from react"
    }
    table {
        tbody {
            for (i in 0..<gridHeight) {
                tr {
                    key = "row-${i}"
                    for (j in 0..<gridWidth) {
                        td {
                            key = "cell-${i}-${j}"
                            onClick = {
                                window.alert("Clicked on cell ${i}-${j}")
                            }
                        }
                    }
                }
            }
        }
    }
}

fun main() {
    val root = document.createElement("div")
    root.setAttribute("id", "root")
    document.body.appendChild(root)
    createRoot(root).render(App.create())
}
