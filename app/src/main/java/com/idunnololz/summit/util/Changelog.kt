package com.idunnololz.summit.util

import com.idunnololz.summit.lemmy.PostRef
import com.idunnololz.summit.main.MainActivity

/*
 * Patch notes/changelog stuff.
 *
 * WARNING: DO NOT CHANGE THIS FILE'S FORMAT. android.yml assumes this file has a particular format
 * to fetch changelog data to publish to GitHub.
 */

val changeLogPostRef
  get() = PostRef("lemmy.world", 54865136)

fun MainActivity.launchChangelog() {
  launchPage(changeLogPostRef, switchToNativeInstance = true)
}
fun BaseFragment<*>.launchChangelog() {
  getMainActivity()?.launchChangelog()
}
