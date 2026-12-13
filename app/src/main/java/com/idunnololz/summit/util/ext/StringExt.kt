package com.idunnololz.summit.util.ext

import androidx.core.text.BidiFormatter

fun String.count(element: String): Int {
  var count = 0

  // Check if the string contains the element at all
  var lastIndex = indexOf(element, 0)
  while (lastIndex >= 0) {
    count += 1

    // Find the next occurence
    lastIndex = indexOf(element, lastIndex + 1)
  }

  return count
}

fun String.toBidiSafe(): String {
  // Remove Unicode Bidi_Control characters before adding the formatter's own marks.
  // These mess with BidiFormatter.
  val text = filterNot {
    it == '\u061C' || it in '\u200E'..'\u200F' || it in '\u202A'..'\u202E' || it in '\u2066'..'\u2069'
  }
  return BidiFormatter.getInstance().unicodeWrap(text)
}
