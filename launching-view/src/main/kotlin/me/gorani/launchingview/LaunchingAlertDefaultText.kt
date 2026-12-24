package me.gorani.launchingview

/**
 * Fallback alert text used when the Remote Config title or message is empty.
 *
 * A `null` value uses the Korean or English text bundled with the library, chosen by the current
 * locale like the iOS `LaunchingView`. A blank title shows the application label (the Android
 * counterpart of `Bundle.main.displayName` on iOS), which is also the bundled notice and
 * fetch-error title. An empty message shows no message.
 */
public data class LaunchingAlertDefaultText(
  val forceUpdate: ForceUpdate = ForceUpdate(),
  val optionalUpdate: OptionalUpdate = OptionalUpdate(),
  val notice: Notice = Notice(),
  val fetchError: FetchError = FetchError(),
) {
  /** Text for the blocking forced-update screen. */
  public data class ForceUpdate(
    val title: String? = null,
    val message: String? = null,
    val done: String? = null,
  )

  /** Text for the optional-update dialog shown above the content. */
  public data class OptionalUpdate(
    val title: String? = null,
    val message: String? = null,
    val cancel: String? = null,
    val done: String? = null,
  )

  /**
   * Text for the notice dialog and the terminating notice screen.
   *
   * Both have a single button, so unlike iOS there is no `cancel` text.
   */
  public data class Notice(
    val title: String? = null,
    val message: String? = null,
    val done: String? = null,
  )

  /**
   * Text for the dialog shown when `LaunchingServiceClient.fetchAppUpdateStatus` throws.
   *
   * iOS shows the system alert button here; Android has no system default, so the button text is configurable.
   */
  public data class FetchError(
    val title: String? = null,
    val done: String? = null,
  )
}
