package app.lichvannien.domain.note

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class EditorHistoryTest {

    @Test
    fun undoRedoAndMaxStepsCap_behaveDeterministically() {
        val history = EditorHistory(maxSteps = 3)
        history.recordBeforeChange(RichNote("v0"))
        history.recordBeforeChange(RichNote("v1"))
        history.recordBeforeChange(RichNote("v2"))
        history.recordBeforeChange(RichNote("v3")) // drops v0

        assertTrue(history.canUndo)
        val u1 = history.undo(RichNote("v4"))
        assertEquals("v3", u1?.text)
        assertTrue(history.canRedo)

        val r1 = history.redo(u1!!)
        assertEquals("v4", r1?.text)
        assertFalse(history.canRedo)

        assertNotNull(history.undo(RichNote("v4")))
        assertNotNull(history.undo(RichNote("v3")))
        assertNotNull(history.undo(RichNote("v2")))
        assertFalse(history.canUndo)
    }
}
