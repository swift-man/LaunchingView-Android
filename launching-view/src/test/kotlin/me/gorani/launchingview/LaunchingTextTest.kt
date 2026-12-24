package me.gorani.launchingview

import android.content.res.Configuration
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import java.net.URI
import me.gorani.launchingservice.AppUpdateStatus
import me.gorani.launchingservice.LaunchingServiceClient
import me.gorani.launchingservice.UpdateAlert
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Bundled default text per locale, and how app-supplied text overrides it field by field. */
@RunWith(RobolectricTestRunner::class)
class LaunchingTextTest {
  @get:Rule
  val composeRule = createAndroidComposeRule<ComponentActivity>()

  private val emptyAlert = UpdateAlert("", "", URI("https://example.com/update"))

  @Test
  @Config(qualifiers = "ko")
  fun `forced update without remote text shows Korean text on a Korean device`() {
    show(AppUpdateStatus.ForcedUpdateRequired(emptyAlert))

    assertDisplayed("업데이트가 필요합니다", "최신 버전으로 업데이트한 후 이용해 주세요.", "업데이트")
  }

  @Test
  @Config(qualifiers = "ko")
  fun `optional update without remote text shows Korean text on a Korean device`() {
    show(AppUpdateStatus.OptionalUpdateRequired(emptyAlert))

    assertDisplayed("새 버전이 있어요", "지금 업데이트하시겠어요?", "나중에", "업데이트")
  }

  @Test
  @Config(qualifiers = "fr")
  fun `an unsupported locale shows English text`() {
    show(AppUpdateStatus.ForcedUpdateRequired(emptyAlert))

    assertDisplayed("Update required", "Update to the latest version to continue.", "Update")
  }

  @Test
  @Config(qualifiers = "ko")
  fun `overriding one field keeps the bundled text of the others`() {
    show(
      AppUpdateStatus.ForcedUpdateRequired(emptyAlert),
      LaunchingAlertDefaultText(forceUpdate = LaunchingAlertDefaultText.ForceUpdate(done = "스토어 열기")),
    )

    assertDisplayed("업데이트가 필요합니다", "최신 버전으로 업데이트한 후 이용해 주세요.", "스토어 열기")
  }

  @Test
  fun `the preferred language decides the text when several are set`() {
    assertEquals("Update", updateTextFor("en-US,ko-KR"))
    assertEquals("업데이트", updateTextFor("ko-KR,en-US"))
  }

  @Test
  fun `a blank override is kept instead of the bundled text`() {
    val text = LaunchingAlertDefaultText(
      forceUpdate = LaunchingAlertDefaultText.ForceUpdate(title = "", message = ""),
    ).resolve(testStrings.copy(forceTitle = "Bundled title", forceMessage = "Bundled message"))

    assertEquals("", text.forceUpdate.title)
    assertEquals("", text.forceUpdate.message)
  }

  private fun updateTextFor(languageTags: String): String {
    val configuration = Configuration(composeRule.activity.resources.configuration)
    configuration.setLocales(LocaleList.forLanguageTags(languageTags))
    return composeRule.activity.createConfigurationContext(configuration).getString(R.string.launching_view_update)
  }

  private fun show(status: AppUpdateStatus, defaultText: LaunchingAlertDefaultText = LaunchingAlertDefaultText()) {
    composeRule.setContent {
      AsyncLaunchingView(content = {}, service = LaunchingServiceClient { status }, defaultText = defaultText)
    }
    composeRule.waitForIdle()
  }

  private fun assertDisplayed(vararg texts: String) {
    texts.forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
  }
}
