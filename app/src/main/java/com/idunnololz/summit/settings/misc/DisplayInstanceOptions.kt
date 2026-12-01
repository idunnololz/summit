package com.idunnololz.summit.settings.misc

typealias DisplayInstanceOption = Int

@Suppress("ktlint:standard:property-naming")
object DisplayInstanceOptions {
  const val NeverDisplayInstance = 0
  const val OnlyDisplayNonLocalInstances = 1
  const val AlwaysDisplayInstance = 2
}
