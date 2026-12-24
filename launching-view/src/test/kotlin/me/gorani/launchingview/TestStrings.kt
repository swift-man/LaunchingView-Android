package me.gorani.launchingview

/** Fixed bundled text for JVM tests; blank titles exercise the application-label fallback. */
internal val testStrings = LaunchingStrings(
  forceTitle = "",
  forceMessage = "",
  optionalTitle = "",
  optionalMessage = "",
  update = "update",
  later = "cancel",
  done = "done",
)
