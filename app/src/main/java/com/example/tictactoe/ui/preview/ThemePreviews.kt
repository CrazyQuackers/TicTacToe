package com.example.tictactoe.ui.preview

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview

// One annotation that shows a composable in the six configurations we check.
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Hebrew", locale = "he", showBackground = true)
@Preview(name = "Font 200%", fontScale = 2f, showBackground = true)
@Preview(name = "Small phone", widthDp = 320, showBackground = true)
@Preview(name = "Tablet", device = "spec:width=1280dp,height=800dp,dpi=240", showBackground = true)
annotation class ThemePreviews
