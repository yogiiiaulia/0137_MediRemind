package com.mediremind.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mediremind.R

/** Halaman dengan header bergradasi. */
@Composable
fun Page(title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxSize().systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
) {
    val gradient = Brush.linearGradient(listOf(Color(0xFF00695C), Color(0xFF26A69A)))
    Column(Modifier.fillMaxWidth().background(gradient, RoundedCornerShape(28.dp)).padding(24.dp)) {
        Text("✚ ${stringResource(R.string.app_name)}", color = Color.White)
        Spacer(Modifier.height(12.dp))
        Text(title, color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Text(subtitle ?: stringResource(R.string.tagline), color = Color.White)
    }
    content()
}
