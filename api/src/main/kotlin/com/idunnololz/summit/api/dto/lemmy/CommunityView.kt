package com.idunnololz.summit.api.dto.lemmy

data class CommunityView(
  val community: Community,
  val subscribed: SubscribedType,
  val blocked: Boolean,
  val counts: CommunityAggregates,
)
