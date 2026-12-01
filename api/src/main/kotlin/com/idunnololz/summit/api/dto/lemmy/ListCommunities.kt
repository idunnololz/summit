package com.idunnololz.summit.api.dto.lemmy

data class ListCommunities(
  val type_: ListingType? = null,
  val sort: SortType? = null,
  val page: Int? = null,
  val limit: Int? = null,
  val page_cursor: String? = null,
)
