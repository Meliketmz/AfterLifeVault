package com.afterlifevault.app.ui.vault

import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class RecoveryInputClipboardTest {
    @Test
    fun preservesManualPasteAndBlocksRecoveryFieldClipboardWrites() {
        val source = AnnotatedString("sentetik pano içeriği")
        var contents = source
        val clipboard = object : ClipboardManager {
            override fun getText(): AnnotatedString = contents
            override fun setText(annotatedString: AnnotatedString) {
                contents = annotatedString
            }
        }
        val protected = RecoveryInputClipboard(clipboard)
        protected.setText(AnnotatedString("sentetik kurtarma girdisi"))
        assertEquals(source, protected.getText())
        assertEquals(source, contents)
    }
}
