package app.lichvannien.domain.note

/**
 * Bounded Undo/Redo ring buffer for the Rich Note editor (max 50 steps).
 */
class EditorHistory(
    private val maxSteps: Int = DEFAULT_MAX_STEPS,
) {
    private val undoStack = ArrayDeque<RichNote>()
    private val redoStack = ArrayDeque<RichNote>()

    val canUndo: Boolean
        get() = undoStack.isNotEmpty()

    val canRedo: Boolean
        get() = redoStack.isNotEmpty()

    fun reset() {
        undoStack.clear()
        redoStack.clear()
    }

    fun recordBeforeChange(snapshot: RichNote) {
        if (undoStack.lastOrNull() == snapshot) return
        if (undoStack.size >= maxSteps) {
            undoStack.removeFirst()
        }
        undoStack.addLast(snapshot)
        redoStack.clear()
    }

    fun undo(current: RichNote): RichNote? {
        if (undoStack.isEmpty()) return null
        val previous = undoStack.removeLast()
        if (redoStack.size >= maxSteps) {
            redoStack.removeFirst()
        }
        redoStack.addLast(current)
        return previous
    }

    fun redo(current: RichNote): RichNote? {
        if (redoStack.isEmpty()) return null
        val next = redoStack.removeLast()
        if (undoStack.size >= maxSteps) {
            undoStack.removeFirst()
        }
        undoStack.addLast(current)
        return next
    }

    companion object {
        const val DEFAULT_MAX_STEPS = 50
    }
}
