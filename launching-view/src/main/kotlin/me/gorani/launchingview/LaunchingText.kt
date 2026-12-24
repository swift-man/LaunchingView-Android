package me.gorani.launchingview

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/** Text bundled with the library, in the current locale. */
internal data class LaunchingStrings(
  val forceTitle: String,
  val forceMessage: String,
  val optionalTitle: String,
  val optionalMessage: String,
  val update: String,
  val later: String,
  val done: String,
)

@Composable
internal fun launchingStrings(): LaunchingStrings = LaunchingStrings(
  forceTitle = stringResource(R.string.launching_view_force_title),
  forceMessage = stringResource(R.string.launching_view_force_message),
  optionalTitle = stringResource(R.string.launching_view_optional_title),
  optionalMessage = stringResource(R.string.launching_view_optional_message),
  update = stringResource(R.string.launching_view_update),
  later = stringResource(R.string.launching_view_later),
  done = stringResource(R.string.launching_view_done),
)

/** [LaunchingAlertDefaultText] with every `null` replaced; blank titles still mean the application label. */
internal data class LaunchingText(
  val forceUpdate: ForceUpdate,
  val optionalUpdate: OptionalUpdate,
  val notice: Notice,
  val fetchError: FetchError,
) {
  internal data class ForceUpdate(val title: String, val message: String, val done: String)

  internal data class OptionalUpdate(val title: String, val message: String, val cancel: String, val done: String)

  internal data class Notice(val title: String, val message: String, val done: String)

  internal data class FetchError(val title: String, val done: String)
}

internal fun LaunchingAlertDefaultText.resolve(strings: LaunchingStrings): LaunchingText = LaunchingText(
  forceUpdate = LaunchingText.ForceUpdate(
    title = forceUpdate.title ?: strings.forceTitle,
    message = forceUpdate.message ?: strings.forceMessage,
    done = forceUpdate.done ?: strings.update,
  ),
  optionalUpdate = LaunchingText.OptionalUpdate(
    title = optionalUpdate.title ?: strings.optionalTitle,
    message = optionalUpdate.message ?: strings.optionalMessage,
    cancel = optionalUpdate.cancel ?: strings.later,
    done = optionalUpdate.done ?: strings.update,
  ),
  notice = LaunchingText.Notice(
    title = notice.title.orEmpty(),
    message = notice.message.orEmpty(),
    done = notice.done ?: strings.done,
  ),
  fetchError = LaunchingText.FetchError(
    title = fetchError.title.orEmpty(),
    done = fetchError.done ?: strings.done,
  ),
)
