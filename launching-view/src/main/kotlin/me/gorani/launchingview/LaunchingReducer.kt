package me.gorani.launchingview

import java.net.URI
import me.gorani.launchingservice.AppUpdateStatus
import me.gorani.launchingview.LaunchingAction.BlockingButtonTapped
import me.gorani.launchingview.LaunchingAction.FetchCancelled
import me.gorani.launchingview.LaunchingAction.FetchErrorDismissed
import me.gorani.launchingview.LaunchingAction.FetchFailed
import me.gorani.launchingview.LaunchingAction.FetchRequested
import me.gorani.launchingview.LaunchingAction.NoticeDismissed
import me.gorani.launchingview.LaunchingAction.OptionalUpdateCancelled
import me.gorani.launchingview.LaunchingAction.OptionalUpdateDoneTapped
import me.gorani.launchingview.LaunchingAction.StatusReceived

/**
 * Pure state machine ported branch by branch from the iOS `Launching` TCA reducer.
 *
 * Effects are returned instead of executed so the transitions can be verified with JVM unit tests.
 * [defaultTextProvider] and [appNameProvider] are read on every action, so the owning store can
 * live across default-text changes without resetting the launch policy it already fetched.
 */
internal class LaunchingReducer(
  private val defaultTextProvider: () -> LaunchingText,
  private val appNameProvider: () -> String,
) {
  constructor(defaultText: LaunchingText, appName: String) :
    this({ defaultText }, { appName })

  private val defaultText: LaunchingText
    get() = defaultTextProvider()

  private val appName: String
    get() = appNameProvider()

  fun reduce(state: LaunchingState, action: LaunchingAction): LaunchingTransition = when (action) {
    FetchRequested -> requestFetch(state)
    FetchCancelled -> finishFetch(state) { it }
    is StatusReceived -> finishFetch(state) { apply(it, action.status) }
    is FetchFailed -> fail(state, action.message)
    FetchErrorDismissed -> requestFetch(state.copy(fetchErrorAlert = null))
    OptionalUpdateCancelled -> LaunchingTransition(optionalUpdateClosed(state))
    is OptionalUpdateDoneTapped -> optionalUpdateDone(state, action.doneUri)
    NoticeDismissed -> noticeDismissed(state)
    is BlockingButtonTapped -> LaunchingTransition(state, openUri(action.linkUri))
  }

  /**
   * State to start from when [status] was restored from saved state after Activity re-creation.
   *
   * The blocking screen and content visibility always come back. The optional-update and notice
   * dialogs come back only when they were still visible when the state was saved, so a dialog the
   * user had dismissed stays dismissed and one they had not stays open, as it does on iOS.
   * [noticeDismissed] and [optionalUpdateDismissed] keep a dismissed dialog closed on the fetches
   * after the restore as well.
   */
  fun restore(
    status: AppUpdateStatus,
    optionalDialogVisible: Boolean,
    noticeDialogVisible: Boolean,
    noticeDismissed: Boolean,
    optionalUpdateDismissed: Boolean,
  ): LaunchingState {
    val state = apply(LaunchingState(), status)
    return state.copy(
      optionalUpdateAlert = state.optionalUpdateAlert.takeIf { optionalDialogVisible },
      noticeAlert = state.noticeAlert.takeIf { noticeDialogVisible },
      isNoticeDismissed = noticeDismissed,
      isOptionalUpdateDismissed = optionalUpdateDismissed,
    )
  }

  private fun requestFetch(state: LaunchingState): LaunchingTransition =
    if (state.isFetching) {
      LaunchingTransition(state.copy(hasPendingFetch = true))
    } else {
      LaunchingTransition(state.copy(isFetching = true), listOf(LaunchingEffect.Fetch))
    }

  private fun finishFetch(
    state: LaunchingState,
    transform: (LaunchingState) -> LaunchingState,
  ): LaunchingTransition {
    val hasPendingFetch = state.hasPendingFetch
    val next = transform(state.copy(isFetching = false, hasPendingFetch = false))
    return fetchAgainIfNeeded(next, hasPendingFetch)
  }

  private fun apply(state: LaunchingState, status: AppUpdateStatus): LaunchingState {
    // The notice's only button opens its link. Showing the same notice again on the way back from
    // that link would send the user out on every return and never let them reach the content.
    val isNoticeDismissed = state.isNoticeDismissed && state.appUpdateStatus == status
    // The same holds for a postponed optional update: showing it again on every return would keep
    // interrupting whatever the user went back to.
    val isOptionalUpdateDismissed = state.isOptionalUpdateDismissed && state.appUpdateStatus == status
    val base = state.copy(
      appUpdateStatus = status,
      isNoticeDismissed = isNoticeDismissed,
      isOptionalUpdateDismissed = isOptionalUpdateDismissed,
      fetchErrorAlert = null,
    )
    return when (status) {
      AppUpdateStatus.Valid -> base.copy(
        displayContentView = true,
        blockingAlert = null,
        optionalUpdateAlert = null,
        noticeAlert = null,
      )

      is AppUpdateStatus.ForcedUpdateRequired -> base.copy(
        displayContentView = false,
        optionalUpdateAlert = null,
        noticeAlert = null,
        blockingAlert = LaunchingState.BlockingAlert(
          kind = LaunchingState.BlockingAlert.Kind.Update,
          title = status.alert.title.ifEmpty { titleOrAppName(defaultText.forceUpdate.title) },
          message = status.alert.message.ifEmpty { defaultText.forceUpdate.message },
          buttonTitle = defaultText.forceUpdate.done,
          linkUri = status.alert.doneUri,
        ),
      )

      is AppUpdateStatus.OptionalUpdateRequired -> base.copy(
        displayContentView = true,
        blockingAlert = null,
        noticeAlert = null,
        optionalUpdateAlert = LaunchingState.OptionalUpdateAlert(
          title = status.alert.title.ifEmpty { titleOrAppName(defaultText.optionalUpdate.title) },
          message = status.alert.message.ifEmpty { defaultText.optionalUpdate.message },
          cancel = defaultText.optionalUpdate.cancel,
          done = defaultText.optionalUpdate.done,
          doneUri = status.alert.doneUri,
        ).takeUnless { isOptionalUpdateDismissed },
      )

      is AppUpdateStatus.Notice -> {
        val title = status.alert.title.ifEmpty { titleOrAppName(defaultText.notice.title) }
        val message = status.alert.message.ifEmpty { defaultText.notice.message }
        if (status.alert.terminateOnDismiss) {
          base.copy(
            displayContentView = false,
            optionalUpdateAlert = null,
            noticeAlert = null,
            blockingAlert = LaunchingState.BlockingAlert(
              kind = LaunchingState.BlockingAlert.Kind.Notice,
              title = title,
              message = message,
              buttonTitle = defaultText.notice.done,
              linkUri = status.alert.doneUri,
            ),
          )
        } else {
          base.copy(
            displayContentView = true,
            optionalUpdateAlert = null,
            blockingAlert = null,
            noticeAlert = LaunchingState.NoticeDialogAlert(
              title = title,
              message = message,
              done = defaultText.notice.done,
            ).takeUnless { isNoticeDismissed },
          )
        }
      }
    }
  }

  private fun fail(state: LaunchingState, message: String): LaunchingTransition {
    val hasPendingFetch = state.hasPendingFetch
    val next = state.copy(isFetching = false, hasPendingFetch = false)
    if (hasPendingFetch) return requestFetch(next)

    return LaunchingTransition(
      next.copy(
        optionalUpdateAlert = null,
        noticeAlert = null,
        fetchErrorAlert = LaunchingState.FetchErrorAlert(
          title = titleOrAppName(defaultText.fetchError.title),
          message = message,
          done = defaultText.fetchError.done,
        ),
      ),
    )
  }

  private fun optionalUpdateClosed(state: LaunchingState): LaunchingState = state.copy(
    optionalUpdateAlert = null,
    isOptionalUpdateDismissed = state.appUpdateStatus is AppUpdateStatus.OptionalUpdateRequired,
  )

  private fun optionalUpdateDone(state: LaunchingState, doneUri: URI?): LaunchingTransition {
    val next = optionalUpdateClosed(state)
    val effects = when (state.appUpdateStatus) {
      is AppUpdateStatus.OptionalUpdateRequired -> openUri(doneUri)
      else -> emptyList()
    }
    return LaunchingTransition(next, effects)
  }

  private fun noticeDismissed(state: LaunchingState): LaunchingTransition {
    val next = state.copy(noticeAlert = null)
    val status = state.appUpdateStatus as? AppUpdateStatus.Notice ?: return LaunchingTransition(next)
    if (status.alert.terminateOnDismiss) return LaunchingTransition(next)
    return LaunchingTransition(next.copy(isNoticeDismissed = true), openUri(status.alert.doneUri))
  }

  private fun fetchAgainIfNeeded(state: LaunchingState, hasPendingFetch: Boolean): LaunchingTransition =
    if (hasPendingFetch) requestFetch(state) else LaunchingTransition(state)

  private fun openUri(uri: URI?): List<LaunchingEffect> =
    if (uri == null) emptyList() else listOf(LaunchingEffect.OpenUri(uri))

  private fun titleOrAppName(title: String): String = title.ifBlank { appName }
}
