package com.example.free_cals
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextBox(modifier: Modifier = Modifier) {

    var showText by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .width(120.dp)
            .height(32.dp)
            .pointerInput(Unit) {
                var drag = 0f

                detectVerticalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = {
                        if (drag < -40.dp.toPx()) showText = true
                    }
                ) { change, dragAmount ->
                    change.consume()
                    drag += dragAmount
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(100.dp, 5.dp)
                .background(Color.Gray, RoundedCornerShape(50.dp))
        )
    }

    if (showText) {
        ModalBottomSheet(
            onDismissRequest = { showText = false }
        ) {
            Text("Hello", modifier = Modifier.padding(32.dp))
        }
    }
}