package com.idunnololz.summit.api

data class ApiInfo(
  val instance: String?,
  val backendType: ApiType?,
  val downvoteAllowed: Boolean,
) {

  fun supportsFeature(apiFeature: ApiFeature): Boolean = when (backendType) {
    ApiType.LemmyV3 ->
      when (apiFeature) {
        ApiFeature.Reports -> true
        ApiFeature.Register -> true
        ApiFeature.Downvoted -> true
        ApiFeature.UploadsList -> true
        ApiFeature.Downvote -> downvoteAllowed
        ApiFeature.SearchAll -> true
        ApiFeature.GetCommunitiesAll -> true
        ApiFeature.GetPostsByCursor -> true
        ApiFeature.ListByCursorRequired -> false
        ApiFeature.HtmlCommunityDescriptions -> false
      }
    ApiType.LemmyV4 ->
      when (apiFeature) {
        ApiFeature.Reports -> true
        ApiFeature.Register -> true
        ApiFeature.Downvoted -> true
        ApiFeature.UploadsList -> true
        ApiFeature.Downvote -> downvoteAllowed
        ApiFeature.SearchAll -> true
        ApiFeature.GetCommunitiesAll -> true
        ApiFeature.GetPostsByCursor -> true
        ApiFeature.ListByCursorRequired -> true
        ApiFeature.HtmlCommunityDescriptions -> false
      }
    ApiType.PieFedAlpha ->
      when (apiFeature) {
        ApiFeature.Reports -> false
        ApiFeature.Register -> false
        ApiFeature.Downvoted -> false
        ApiFeature.UploadsList -> false
        ApiFeature.Downvote -> downvoteAllowed
        ApiFeature.SearchAll -> false
        ApiFeature.GetCommunitiesAll -> false
        ApiFeature.GetPostsByCursor -> false
        ApiFeature.ListByCursorRequired -> false
        ApiFeature.HtmlCommunityDescriptions -> true
      }
    null ->
      when (apiFeature) {
        ApiFeature.Reports -> false
        ApiFeature.Register -> false
        ApiFeature.Downvoted -> false
        ApiFeature.UploadsList -> false
        ApiFeature.Downvote -> downvoteAllowed
        ApiFeature.SearchAll -> false
        ApiFeature.GetCommunitiesAll -> false
        ApiFeature.GetPostsByCursor -> false
        ApiFeature.ListByCursorRequired -> false
        ApiFeature.HtmlCommunityDescriptions -> false
      }
  }
}
