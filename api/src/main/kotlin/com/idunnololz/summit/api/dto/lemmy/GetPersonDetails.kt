package com.idunnololz.summit.api.dto.lemmy

data class GetPersonDetails(
  val person_id: PersonId? = null,
  val username: String? = null,
  val sort: SortType? = null,
  val page: Int? = null,
  val limit: Int? = null,
  val community_id: CommunityId? = null,
  val saved_only: Boolean? = null,
  val include_content: Boolean? = null,
)
