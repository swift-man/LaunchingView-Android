package me.gorani.launchingview

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.net.URI
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BlockingLaunchViewTest {
  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val barHeight = 48.dp

  @Test
  fun `the button of a long notice scrolls clear of the navigation bar`() {
    showEdgeToEdge(message = (1..80).joinToString("\n") { "Line $it" })

    repeat(10) { composeRule.onRoot().performTouchInput { swipeUp() } }
    composeRule.waitForIdle()

    val buttonBottom = composeRule.onNodeWithText("OK").getUnclippedBoundsInRoot().bottom
    val navigationBarTop = rootHeight() - barHeight
    assertTrue("button bottom $buttonBottom is under the bar at $navigationBarTop", buttonBottom <= navigationBarTop)
  }

  @Test
  fun `the title is a heading`() {
    showEdgeToEdge(message = "Please read")

    composeRule.onNodeWithText("Notice").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
  }

  private fun rootHeight(): Dp = composeRule.onRoot().getUnclippedBoundsInRoot().let { it.bottom - it.top }

  private fun showEdgeToEdge(message: String) {
    composeRule.runOnUiThread { WindowCompat.setDecorFitsSystemWindows(composeRule.activity.window, false) }
    composeRule.setContent {
      BlockingLaunchView(
        kind = LaunchingState.BlockingAlert.Kind.Notice,
        title = "Notice",
        message = message,
        buttonTitle = "OK",
        linkUri = URI("https://example.com/notice"),
        onButtonTapped = {},
      )
    }
    val barPixels = with(composeRule.density) { barHeight.roundToPx() }
    composeRule.runOnUiThread {
      ViewCompat.dispatchApplyWindowInsets(
        composeRule.activity.window.decorView,
        WindowInsetsCompat.Builder()
          .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, barPixels, 0, 0))
          .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, barPixels))
          .build(),
      )
    }
    composeRule.waitForIdle()
  }
}
