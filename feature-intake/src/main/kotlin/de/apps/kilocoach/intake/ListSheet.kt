// Diese Datei enthält ListSheet, das gemeinsame ModalBottomSheet für Fenster mit Liste: Scrollen und Wischen im Inhalt schließt es nie.
// Eingaben sind der Inhalt und onDismiss; geschlossen wird über den Griff (Ziehen oder Tippen), Zurück und Tippen daneben.
// Genutzt wird es von photo/edit/FoodSearchSheet, drinks/DrinkCatalogSheet, drinks/DrinkPickSheet und dishes/DishPickSheet.
package de.apps.kilocoach.intake

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** So weit muss der Griff nach unten gezogen werden, damit das Sheet schließt. */
private val HANDLE_CLOSE_DISTANCE = 24.dp

/**
 * Sheet mit Rändern und Abständen für Titel, Suchfeld und Liste.
 * Die Wischgesten von Material 3 sind aus: Es federt nach schnellem Scrollen über die Endlage hinaus, und der nächste Wischer schließt es dann fälschlich (material3 1.4.0).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ListSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val dragToClose = Modifier.pointerInput(sheetState) {
        var dragged = 0f
        detectVerticalDragGestures(
            onDragStart = { dragged = 0f },
            onDragEnd = {
                if (dragged > HANDLE_CLOSE_DISTANCE.toPx()) {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { if (!sheetState.isVisible) currentOnDismiss() }
                }
            },
        ) { _, dy -> dragged += dy }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetGesturesEnabled = false,
        dragHandle = { BottomSheetDefaults.DragHandle(dragToClose) },
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}
