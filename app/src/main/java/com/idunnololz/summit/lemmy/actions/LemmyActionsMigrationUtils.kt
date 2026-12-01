package com.idunnololz.summit.lemmy.actions

import androidx.room.util.getColumnIndexOrThrow
import androidx.sqlite.db.SupportSQLiteDatabase

fun getAllFailedActions(
  db: SupportSQLiteDatabase,
  converters: LemmyActionConverters,
): List<OldLemmyFailedAction> {
  val sql = "SELECT * FROM lemmy_failed_actions"
  return db.query(sql).let { connection ->
    val cursor = connection
    try {
      val columnIndexOfId: Int = connection.getColumnIndexOrThrow("id")
      val columnIndexOfTs: Int = connection.getColumnIndexOrThrow("ts")
      val columnIndexOfCreationTs: Int = connection.getColumnIndexOrThrow("cts")
      val columnIndexOfFailedTs: Int = connection.getColumnIndexOrThrow("fts")
      val columnIndexOfError: Int = connection.getColumnIndexOrThrow("error")
      val columnIndexOfInfo: Int = connection.getColumnIndexOrThrow("info")
      val columnIndexOfSeen: Int = connection.getColumnIndexOrThrow("seen")
      val result: MutableList<OldLemmyFailedAction> = mutableListOf()
      while (cursor.moveToNext()) {
        val item: OldLemmyFailedAction
        val tmpId: Long
        tmpId = cursor.getLong(columnIndexOfId)
        val tmpTs: Long
        tmpTs = cursor.getLong(columnIndexOfTs)
        val tmpCreationTs: Long
        tmpCreationTs = cursor.getLong(columnIndexOfCreationTs)
        val tmpFailedTs: Long
        tmpFailedTs = cursor.getLong(columnIndexOfFailedTs)
        val tmpError: LemmyActionFailureReason
        val tmp: String
        tmp = cursor.getString(columnIndexOfError)

        val tmp1: LemmyActionFailureReason? =
          converters.stringToLemmyActionFailureReason(tmp)
        if (tmp1 == null) {
          error(
            "Expected NON-NULL 'com.idunnololz.summit.lemmy.actions.LemmyActionFailureReason', but it was NULL.",
          )
        } else {
          tmpError = tmp1
        }
        val tmpInfo: ActionInfo?
        val tmp2: String?
        if (cursor.isNull(columnIndexOfInfo)) {
          tmp2 = null
        } else {
          tmp2 = cursor.getString(columnIndexOfInfo)
        }
        if (tmp2 == null) {
          tmpInfo = null
        } else {
          tmpInfo = converters.stringToActionInfo(tmp2)
        }
        val tmpSeen: Boolean?
        val tmp3: Int?
        if (cursor.isNull(columnIndexOfSeen)) {
          tmp3 = null
        } else {
          tmp3 = cursor.getLong(columnIndexOfSeen).toInt()
        }
        tmpSeen = tmp3?.let { it != 0 }
        item =
          OldLemmyFailedAction(
            tmpId,
            tmpTs,
            tmpCreationTs,
            tmpFailedTs,
            tmpError,
            tmpInfo,
            tmpSeen,
          )
        result.add(item)
      }
      result
    } finally {
      cursor.close()
    }
  }
}

fun getAllCompletedActions(
  db: SupportSQLiteDatabase,
  converters: LemmyActionConverters,
): List<OldLemmyCompletedAction> {
  val sql = "SELECT * FROM lemmy_completed_actions"
  return db.query(sql).let { connection ->
    val cursor = connection
    try {
      val columnIndexOfId: Int = connection.getColumnIndexOrThrow("id")
      val columnIndexOfTs: Int = connection.getColumnIndexOrThrow("ts")
      val columnIndexOfCreationTs: Int = connection.getColumnIndexOrThrow("cts")
      val columnIndexOfInfo: Int = connection.getColumnIndexOrThrow("info")
      val result: MutableList<OldLemmyCompletedAction> = mutableListOf()
      while (cursor.moveToNext()) {
        val item: OldLemmyCompletedAction
        val tmpId: Long
        tmpId = cursor.getLong(columnIndexOfId)
        val tmpTs: Long
        tmpTs = cursor.getLong(columnIndexOfTs)
        val tmpCreationTs: Long
        tmpCreationTs = cursor.getLong(columnIndexOfCreationTs)
        val tmpInfo: ActionInfo?
        val tmp: String?
        if (cursor.isNull(columnIndexOfInfo)) {
          tmp = null
        } else {
          tmp = cursor.getString(columnIndexOfInfo)
        }
        if (tmp == null) {
          tmpInfo = null
        } else {
          tmpInfo = converters.stringToActionInfo(tmp)
        }
        item = OldLemmyCompletedAction(tmpId, tmpTs, tmpCreationTs, tmpInfo)
        result.add(item)
      }
      result
    } finally {
      cursor.close()
    }
  }
}
