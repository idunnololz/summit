package com.idunnololz.summit.api.dto.lemmy

data class Search(
  val q: String,
  val community_id: CommunityId? = null,
  val community_name: String? = null,
  val creator_id: PersonId? = null,
  val type_: SearchType? = null,
  val sort: SortType? = null,
  val listing_type: ListingType? = null,
  val page: Int? = null,
  val limit: Int? = null,
  val page_cursor: String? = null,
)
