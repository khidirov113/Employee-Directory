package com.example.employeedirectory.presentation.screens.employee.employeelist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.employeedirectory.R
import com.example.employeedirectory.presentation.ui.theme.EmployeeDirectoryTheme

@Composable
fun ThemaButton() {
    var darkThema by remember { mutableStateOf(false) }

    val iconId = if (darkThema) R.drawable.ic_moon else R.drawable.ic_sunny

    val rotationAngle by animateFloatAsState(targetValue = if (darkThema) 0f else 180f)

    EmployeeDirectoryTheme(
        darkTheme = darkThema,
    ) {
        IconButton(
            onClick = { darkThema = !darkThema },
        ) {
            Icon(
                painter = painterResource(id = iconId),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .size(100.dp)
                    .graphicsLayer(rotationZ = rotationAngle),
            )
        }
    }
}

@Preview
@Composable
fun PrT() {
    ThemaButton()
}