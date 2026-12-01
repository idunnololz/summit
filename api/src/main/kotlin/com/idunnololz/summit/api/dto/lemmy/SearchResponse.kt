package com.idunnololz.summit.api.dto.lemmy

data class SearchResponse(
  val type_: SearchType?,
  val comments: List<CommentView>,
  val posts: List<PostView>,
  val communities: List<CommunityView>,
  val users: List<PersonView>,
  val nextCursor: String?,
  val prevCursor: String?,
)
