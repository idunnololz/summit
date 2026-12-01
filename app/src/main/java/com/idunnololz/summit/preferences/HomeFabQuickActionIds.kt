package com.idunnololz.summit.preferences

typealias HomeFabQuickActionId = Int

@Suppress("ktlint:standard:property-naming")
object HomeFabQuickActionIds {
  const val None: HomeFabQuickActionId = 0
  const val CreatePost: HomeFabQuickActionId = 1
  const val HideRead: HomeFabQuickActionId = 2
  const val ToggleNsfwMode: HomeFabQuickActionId = 3
  const val ToggleHideReadMode: HomeFabQuickActionId = 4
  const val RefreshPostFeed: HomeFabQuickActionId = 5
  const val ScrollToTop: HomeFabQuickActionId = 6
}
