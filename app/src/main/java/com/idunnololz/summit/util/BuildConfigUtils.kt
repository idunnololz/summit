package com.idunnololz.summit.util

import com.idunnololz.summit.BuildConfig

val isFdroidBuild: Boolean
  // TARGET is set at compile time.
  @Suppress("SimplifyBooleanWithConstants", "KotlinConstantConditions")
  get() = BuildConfig.TARGET == "fdroid"
