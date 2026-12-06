package com.example.ternakku.ui.components

import androidx.compose.ui.res.dimensionResource
import com.example.ternakku.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.theme.Charcoal
import com.example.ternakku.ui.theme.Coral
import com.example.ternakku.ui.theme.Emerald
import com.example.ternakku.ui.theme.EmeraldDeep
import com.example.ternakku.ui.theme.Graphite
import com.example.ternakku.ui.theme.OnEmerald
import com.example.ternakku.ui.theme.Smoke
import com.example.ternakku.ui.theme.TerjualBg
import com.example.ternakku.ui.theme.TersediaBg

/** Bentuk sudut yang dipakai seragam di seluruh aplikasi. */
val FieldShape: Shape
    @Composable get() = RoundedCornerShape(dimensionResource(R.dimen.corner_field))
val CardShape: Shape
    @Composable get() = RoundedCornerShape(dimensionResource(R.dimen.corner_card))

/** Gradasi hijau untuk elemen utama (logo, avatar, kartu ringkasan). */
val EmeraldGradient = Brush.linearGradient(listOf(Emerald, Color(0xFF059669)))
val HeroGradient = Brush.linearGradient(listOf(EmeraldDeep, Charcoal))

/** Warna text field gelap yang konsisten. */
@Composable
fun ternakTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Emerald,
    unfocusedBorderColor = Smoke,
    focusedContainerColor = Graphite,
    unfocusedContainerColor = Graphite,
    disabledContainerColor = Graphite,
    focusedLeadingIconColor = Emerald,
    focusedLabelColor = Emerald,
    cursorColor = Emerald
)

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Emerald)
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_huge)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.state_circle_size))
                .background(TerjualBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = Coral, modifier = Modifier.size(dimensionResource(R.dimen.icon_state)))
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_large)))
        Text(text = message, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_xlarge)))
        Button(onClick = onRetry, shape = FieldShape) { Text("Coba Lagi", fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
fun EmptyView(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_huge)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.state_circle_size))
                .background(Graphite, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_state))
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_large)))
        Text(
            text = message,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Badge status dengan titik warna: hijau = tersedia, merah = terjual. */
@Composable
fun StatusBadge(status: String?, modifier: Modifier = Modifier) {
    val tersedia = status == StatusHewan.TERSEDIA
    val background = if (tersedia) TersediaBg else TerjualBg
    val foreground = if (tersedia) Emerald else Coral
    Row(
        modifier = modifier
            .background(background, RoundedCornerShape(50))
            .padding(horizontal = dimensionResource(R.dimen.spacing_compact), vertical = dimensionResource(R.dimen.badge_padding_vertical)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.spacing_xsmall))
                .background(foreground, CircleShape)
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.spacing_xsmall)))
        Text(
            text = (status ?: "-").replaceFirstChar { it.uppercase() },
            color = foreground,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Lingkaran berisi huruf depan jenis hewan, contoh: "S" untuk Sapi. */
@Composable
fun AnimalAvatar(text: String?, size: Dp = dimensionResource(R.dimen.avatar_size), highlighted: Boolean = false) {
    val initial = text?.trim()?.firstOrNull()?.uppercase() ?: "?"
    Box(
        modifier = Modifier
            .size(size)
            .then(
                if (highlighted) Modifier.background(EmeraldGradient, CircleShape)
                else Modifier.background(Graphite, CircleShape)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = if (highlighted) OnEmerald else Emerald,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp
        )
    }
}
