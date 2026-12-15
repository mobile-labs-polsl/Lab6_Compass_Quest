package pl.polsl.mt.compass.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import pl.polsl.mt.compass.R

/**
 * Camera preview + on-device QR recognition. Must call [onResult] exactly ONCE with the raw text
 * of the first QR code that was found.
 */
@Composable
fun ScannerScreen(@Suppress("UNUSED_PARAMETER") onResult: (String) -> Unit, onClose: () -> Unit) {
    // TODO Part 7: camera permission, CameraX preview + ML Kit QR scanner, deliver the result once
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        Text(
            stringResource(R.string.scan_hint),
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = 32.dp)
                .background(Color(0x99000000))
                .padding(12.dp),
        )
        Button(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(bottom = 32.dp),
        ) { Text(stringResource(R.string.close)) }
    }
}
