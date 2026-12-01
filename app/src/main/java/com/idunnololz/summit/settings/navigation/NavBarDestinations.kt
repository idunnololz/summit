package com.idunnololz.summit.settings.navigation

typealias NavBarDestId = Int

@Suppress("ktlint:standard:property-naming")
object NavBarDestinations {
  const val Home: NavBarDestId = 1
  const val Saved: NavBarDestId = 2
  const val Search: NavBarDestId = 3
  const val History: NavBarDestId = 4
  const val Inbox: NavBarDestId = 5
  const val Profile: NavBarDestId = 6
  const val You: NavBarDestId = 7

  const val None: NavBarDestId = -1
}
