package com.idunnololz.summit.api.dto.lemmy

data class GetPosts(
  val type_: ListingType? = null,
  val sort: SortType? = null,
  val page: Int? = null,
  val limit: Int? = null,
  val community_id: CommunityId? = null,
  val community_name: String? = null,
  val saved_only: Boolean? = null,
  val liked_only: Boolean? = null,
  val disliked_only: Boolean? = null,
  val cursor: String? = null,
  val page_cursor: String? = null,
  val show_read: Boolean? = null,
)
