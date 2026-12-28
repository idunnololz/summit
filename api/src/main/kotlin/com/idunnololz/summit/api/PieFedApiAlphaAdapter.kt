package com.idunnololz.summit.api

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.idunnololz.summit.api.converters.toAdminPurgeCommentView
import com.idunnololz.summit.api.converters.toAdminPurgeCommunityView
import com.idunnololz.summit.api.converters.toAdminPurgePersonView
import com.idunnololz.summit.api.converters.toAdminPurgePostView
import com.idunnololz.summit.api.converters.toCommentReportView
import com.idunnololz.summit.api.converters.toCommentResponse
import com.idunnololz.summit.api.converters.toCommentView
import com.idunnololz.summit.api.converters.toCommunityModeratorView
import com.idunnololz.summit.api.converters.toCommunityResponse
import com.idunnololz.summit.api.converters.toCommunityView
import com.idunnololz.summit.api.converters.toCreateComment
import com.idunnololz.summit.api.converters.toCreatePost
import com.idunnololz.summit.api.converters.toEditComment
import com.idunnololz.summit.api.converters.toEditPost
import com.idunnololz.summit.api.converters.toGetPersonMentionsResponse
import com.idunnololz.summit.api.converters.toGetRepliesResponse
import com.idunnololz.summit.api.converters.toInstance
import com.idunnololz.summit.api.converters.toLanguage
import com.idunnololz.summit.api.converters.toListCommentLikesResponse
import com.idunnololz.summit.api.converters.toListPostLikesResponse
import com.idunnololz.summit.api.converters.toLoginResponse
import com.idunnololz.summit.api.converters.toModAddCommunityView
import com.idunnololz.summit.api.converters.toModAddView
import com.idunnololz.summit.api.converters.toModBanFromCommunityView
import com.idunnololz.summit.api.converters.toModBanView
import com.idunnololz.summit.api.converters.toModFeaturePostView
import com.idunnololz.summit.api.converters.toModHideCommunityView
import com.idunnololz.summit.api.converters.toModLockPostView
import com.idunnololz.summit.api.converters.toModRemoveCommentView
import com.idunnololz.summit.api.converters.toModRemoveCommunityView
import com.idunnololz.summit.api.converters.toModRemovePostView
import com.idunnololz.summit.api.converters.toModTransferCommunityView
import com.idunnololz.summit.api.converters.toMyUserInfo
import com.idunnololz.summit.api.converters.toPersonView
import com.idunnololz.summit.api.converters.toPostReportView
import com.idunnololz.summit.api.converters.toPostResponse
import com.idunnololz.summit.api.converters.toPostView
import com.idunnololz.summit.api.converters.toPrivateMessageReports
import com.idunnololz.summit.api.converters.toPrivateMessageView
import com.idunnololz.summit.api.converters.toSearchType
import com.idunnololz.summit.api.converters.toSite
import com.idunnololz.summit.api.converters.toSortType
import com.idunnololz.summit.api.converters.toUserRegistration
import com.idunnololz.summit.api.dto.lemmy.AddModToCommunity
import com.idunnololz.summit.api.dto.lemmy.AddModToCommunityResponse
import com.idunnololz.summit.api.dto.lemmy.ApproveRegistrationApplication
import com.idunnololz.summit.api.dto.lemmy.BanFromCommunity
import com.idunnololz.summit.api.dto.lemmy.BanFromCommunityResponse
import com.idunnololz.summit.api.dto.lemmy.BanPerson
import com.idunnololz.summit.api.dto.lemmy.BanPersonResponse
import com.idunnololz.summit.api.dto.lemmy.BlockCommunity
import com.idunnololz.summit.api.dto.lemmy.BlockCommunityResponse
import com.idunnololz.summit.api.dto.lemmy.BlockInstance
import com.idunnololz.summit.api.dto.lemmy.BlockInstanceResponse
import com.idunnololz.summit.api.dto.lemmy.BlockPerson
import com.idunnololz.summit.api.dto.lemmy.BlockPersonResponse
import com.idunnololz.summit.api.dto.lemmy.ChangePassword
import com.idunnololz.summit.api.dto.lemmy.CommentReportResponse
import com.idunnololz.summit.api.dto.lemmy.CommentResponse
import com.idunnololz.summit.api.dto.lemmy.CommunityResponse
import com.idunnololz.summit.api.dto.lemmy.CreateComment
import com.idunnololz.summit.api.dto.lemmy.CreateCommentLike
import com.idunnololz.summit.api.dto.lemmy.CreateCommentReport
import com.idunnololz.summit.api.dto.lemmy.CreateCommunity
import com.idunnololz.summit.api.dto.lemmy.CreatePost
import com.idunnololz.summit.api.dto.lemmy.CreatePostLike
import com.idunnololz.summit.api.dto.lemmy.CreatePostReport
import com.idunnololz.summit.api.dto.lemmy.CreatePrivateMessage
import com.idunnololz.summit.api.dto.lemmy.CreatePrivateMessageReport
import com.idunnololz.summit.api.dto.lemmy.DeleteComment
import com.idunnololz.summit.api.dto.lemmy.DeleteCommunity
import com.idunnololz.summit.api.dto.lemmy.DeleteImage
import com.idunnololz.summit.api.dto.lemmy.DeletePost
import com.idunnololz.summit.api.dto.lemmy.DistinguishComment
import com.idunnololz.summit.api.dto.lemmy.EditComment
import com.idunnololz.summit.api.dto.lemmy.EditCommunity
import com.idunnololz.summit.api.dto.lemmy.EditPost
import com.idunnololz.summit.api.dto.lemmy.FeaturePost
import com.idunnololz.summit.api.dto.lemmy.FederatedInstances
import com.idunnololz.summit.api.dto.lemmy.FollowCommunity
import com.idunnololz.summit.api.dto.lemmy.GetCaptchaResponse
import com.idunnololz.summit.api.dto.lemmy.GetComments
import com.idunnololz.summit.api.dto.lemmy.GetCommentsResponse
import com.idunnololz.summit.api.dto.lemmy.GetCommunity
import com.idunnololz.summit.api.dto.lemmy.GetCommunityResponse
import com.idunnololz.summit.api.dto.lemmy.GetModlog
import com.idunnololz.summit.api.dto.lemmy.GetPersonDetails
import com.idunnololz.summit.api.dto.lemmy.GetPersonDetailsResponse
import com.idunnololz.summit.api.dto.lemmy.GetPersonMentions
import com.idunnololz.summit.api.dto.lemmy.GetPersonMentionsResponse
import com.idunnololz.summit.api.dto.lemmy.GetPost
import com.idunnololz.summit.api.dto.lemmy.GetPostResponse
import com.idunnololz.summit.api.dto.lemmy.GetPosts
import com.idunnololz.summit.api.dto.lemmy.GetPostsResponse
import com.idunnololz.summit.api.dto.lemmy.GetPrivateMessages
import com.idunnololz.summit.api.dto.lemmy.GetReplies
import com.idunnololz.summit.api.dto.lemmy.GetRepliesResponse
import com.idunnololz.summit.api.dto.lemmy.GetReportCountResponse
import com.idunnololz.summit.api.dto.lemmy.GetSite
import com.idunnololz.summit.api.dto.lemmy.GetSiteMetadata
import com.idunnololz.summit.api.dto.lemmy.GetSiteMetadataResponse
import com.idunnololz.summit.api.dto.lemmy.GetSiteResponse
import com.idunnololz.summit.api.dto.lemmy.GetUnreadCount
import com.idunnololz.summit.api.dto.lemmy.GetUnreadCountResponse
import com.idunnololz.summit.api.dto.lemmy.GetUnreadRegistrationApplicationCountResponse
import com.idunnololz.summit.api.dto.lemmy.HideCommunity
import com.idunnololz.summit.api.dto.lemmy.ListCommentLikes
import com.idunnololz.summit.api.dto.lemmy.ListCommentLikesResponse
import com.idunnololz.summit.api.dto.lemmy.ListCommentReports
import com.idunnololz.summit.api.dto.lemmy.ListCommentReportsResponse
import com.idunnololz.summit.api.dto.lemmy.ListCommunities
import com.idunnololz.summit.api.dto.lemmy.ListCommunitiesResponse
import com.idunnololz.summit.api.dto.lemmy.ListMedia
import com.idunnololz.summit.api.dto.lemmy.ListMediaResponse
import com.idunnololz.summit.api.dto.lemmy.ListPostLikes
import com.idunnololz.summit.api.dto.lemmy.ListPostLikesResponse
import com.idunnololz.summit.api.dto.lemmy.ListPostReports
import com.idunnololz.summit.api.dto.lemmy.ListPostReportsResponse
import com.idunnololz.summit.api.dto.lemmy.ListPrivateMessageReports
import com.idunnololz.summit.api.dto.lemmy.ListPrivateMessageReportsResponse
import com.idunnololz.summit.api.dto.lemmy.ListRegistrationApplications
import com.idunnololz.summit.api.dto.lemmy.LocalSite
import com.idunnololz.summit.api.dto.lemmy.LockPost
import com.idunnololz.summit.api.dto.lemmy.Login
import com.idunnololz.summit.api.dto.lemmy.LoginResponse
import com.idunnololz.summit.api.dto.lemmy.MarkAllAsRead
import com.idunnololz.summit.api.dto.lemmy.MarkCommentReplyAsRead
import com.idunnololz.summit.api.dto.lemmy.MarkPersonMentionAsRead
import com.idunnololz.summit.api.dto.lemmy.MarkPostAsRead
import com.idunnololz.summit.api.dto.lemmy.MarkPrivateMessageAsRead
import com.idunnololz.summit.api.dto.lemmy.PersonMentionResponse
import com.idunnololz.summit.api.dto.lemmy.PostReportResponse
import com.idunnololz.summit.api.dto.lemmy.PostResponse
import com.idunnololz.summit.api.dto.lemmy.PrivateMessageReportResponse
import com.idunnololz.summit.api.dto.lemmy.PrivateMessageResponse
import com.idunnololz.summit.api.dto.lemmy.PrivateMessagesResponse
import com.idunnololz.summit.api.dto.lemmy.PurgeComment
import com.idunnololz.summit.api.dto.lemmy.PurgeCommunity
import com.idunnololz.summit.api.dto.lemmy.PurgePerson
import com.idunnololz.summit.api.dto.lemmy.PurgePost
import com.idunnololz.summit.api.dto.lemmy.Register
import com.idunnololz.summit.api.dto.lemmy.RemoveComment
import com.idunnololz.summit.api.dto.lemmy.RemoveCommunity
import com.idunnololz.summit.api.dto.lemmy.RemovePost
import com.idunnololz.summit.api.dto.lemmy.ResolveCommentReport
import com.idunnololz.summit.api.dto.lemmy.ResolveObject
import com.idunnololz.summit.api.dto.lemmy.ResolveObjectResponse
import com.idunnololz.summit.api.dto.lemmy.ResolvePostReport
import com.idunnololz.summit.api.dto.lemmy.ResolvePrivateMessageReport
import com.idunnololz.summit.api.dto.lemmy.SaveComment
import com.idunnololz.summit.api.dto.lemmy.SavePost
import com.idunnololz.summit.api.dto.lemmy.SaveUserSettings
import com.idunnololz.summit.api.dto.lemmy.Search
import com.idunnololz.summit.api.dto.lemmy.SearchResponse
import com.idunnololz.summit.api.dto.lemmy.SiteAggregates
import com.idunnololz.summit.api.dto.lemmy.SiteView
import com.idunnololz.summit.api.dto.lemmy.SuccessResponse
import com.idunnololz.summit.api.dto.lemmy.TransferCommunity
import com.idunnololz.summit.api.dto.piefed.GetComment
import com.idunnololz.summit.api.dto.piefed.GetPrivateMessageConversation
import com.idunnololz.summit.api.dto.piefed.models.CommentView
import com.idunnololz.summit.api.dto.piefed.models.LanguageView
import com.idunnololz.summit.api.dto.piefed.models.ListCommentsResponse
import com.idunnololz.summit.api.dto.piefed.models.PutCommentReportResolveRequest
import com.idunnololz.summit.api.dto.piefed.models.RegistrationApproveRequest
import com.idunnololz.summit.api.dto.piefed.models.UserLoginRequest
import com.idunnololz.summit.api.local.GetModlogResponse
import com.idunnololz.summit.api.local.PagedResponseRegistrationApplicationView
import com.idunnololz.summit.api.local.UnreadCount
import com.idunnololz.summit.api.local.toModEvents
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class PieFedApiAlphaAdapter(
  private val api: PieFedApiAlpha,
  override val instance: String,
  private val apiInfo: ApiInfo,
) : LemmyLikeApi {

  companion object {
    private val gson = GsonBuilder()
      .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
      .create()
  }

  override fun supportsFeature(apiFeature: ApiFeature): Boolean =
    apiInfo.supportsFeature(apiFeature)

  private fun generateHeaders(authorization: String?, force: Boolean): Map<String, String> {
    val headers = mutableMapOf<String, String>()
    if (authorization != null) {
      headers["Authorization"] = authorization
    }
    if (force) {
      headers[CACHE_CONTROL_HEADER] = CACHE_CONTROL_NO_CACHE
    }
    return headers
  }

  fun <T> T.serializeToMap(): Map<String, String> {
    val result: Map<String, String> = convert()
    return result.filterKeys { it != "auth" }
  }

  // convert an object of type I to type O
  private inline fun <I, reified O> I.convert(): O {
    val json = gson.toJson(this)
    return gson.fromJson(
      json,
      object : TypeToken<O>() {}.type,
    )
  }

  override suspend fun getSite(
    authorization: String?,
    args: GetSite,
    force: Boolean,
  ): Result<GetSiteResponse> = retrofitErrorHandler {
    api.getSite(generateHeaders(authorization, force), args.serializeToMap())
  }.map {
    GetSiteResponse(
      site_view = SiteView(
        site = it.site.toSite(),
        local_site = LocalSite(),
        local_site_rate_limit = null,
        counts = SiteAggregates(
          id = null,
          site_id = null,
          users = null,
          posts = null,
          comments = null,
          communities = null,
          users_active_day = null,
          users_active_week = null,
          users_active_month = null,
          users_active_half_year = null,
        ),
      ),
      admins = it.admins.map { it.toPersonView() },
      online = null,
      version = it.version,
      my_user = it.myUser?.toMyUserInfo(),
      all_languages = it.site.allLanguages?.mapNotNull { it.toLanguage() } ?: listOf(),
      discussion_languages = listOf(),
      taglines = listOf(),
      custom_emojis = listOf(),
    )
  }

  override suspend fun getPosts(
    authorization: String?,
    args: GetPosts,
    force: Boolean,
  ): Result<GetPostsResponse> = retrofitErrorHandler {
    api.getPosts(
      generateHeaders(authorization, force),
      args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }
    .map {
      GetPostsResponse(
        posts = it.posts.map { it.toPostView() },
        next_page = null,
        prev_page = null,
      )
    }

  override suspend fun getPost(
    authorization: String?,
    args: GetPost,
    force: Boolean,
  ): Result<GetPostResponse> {
    val headers = generateHeaders(authorization, force)

    if (args.id == null && args.comment_id != null) {
      return retrofitErrorHandler {
        api.getComment(headers, GetComment(args.comment_id).serializeToMap())
      }.fold(
        onSuccess = {
          getPost(
            authorization,
            args.copy(id = it.commentView.post.id),
            force,
          )
        },
        onFailure = {
          Result.failure(it)
        },
      )
    }

    return retrofitErrorHandler {
      api.getPost(
        headers,
        args.serializeToMap(),
      )
    }
      .map {
        GetPostResponse(
          post_view = it.postView.toPostView(),
          community_view = it.communityView!!.toCommunityView(),
          moderators = it.moderators?.map { it.toCommunityModeratorView() } ?: listOf(),
          cross_posts = it.crossPosts?.map { it.toPostView() } ?: listOf(),
          online = 0,
        )
      }
  }

  override suspend fun login(args: Login): Result<LoginResponse> = retrofitErrorHandler {
    api.login(
      headers = generateHeaders(null, false),
      form = UserLoginRequest(
        username = args.username_or_email,
        password = args.password,
      ),
    )
  }.map { it.toLoginResponse() }

  override suspend fun likePost(
    authorization: String?,
    args: CreatePostLike,
  ): Result<PostResponse> =
    retrofitErrorHandler { api.likePost(generateHeaders(authorization, false), args) }
      .map { it.toPostResponse() }

  override suspend fun likeComment(
    authorization: String?,
    args: CreateCommentLike,
  ): Result<CommentResponse> =
    retrofitErrorHandler { api.likeComment(generateHeaders(authorization, false), args) }
      .map { it.toCommentResponse() }

  override suspend fun listCommentVotes(
    authorization: String?,
    args: ListCommentLikes,
    force: Boolean,
  ): Result<ListCommentLikesResponse> = retrofitErrorHandler {
    api.listCommentVotes(
      headers = generateHeaders(authorization, force),
      // piefed is copying lemmy's page index scheme
      form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }.map { it.toListCommentLikesResponse() }

  override suspend fun listPostVotes(
    authorization: String?,
    args: ListPostLikes,
    force: Boolean,
  ): Result<ListPostLikesResponse> = retrofitErrorHandler {
    api.listPostVotes(
      headers = generateHeaders(authorization, force),
      // piefed is copying lemmy's page index scheme
      form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }.map { it.toListPostLikesResponse() }

  override suspend fun createComment(
    authorization: String?,
    args: CreateComment,
  ): Result<CommentResponse> = retrofitErrorHandler {
    api.createComment(generateHeaders(authorization, false), args.toCreateComment())
  }.map { it.toCommentResponse() }

  override suspend fun editComment(
    authorization: String?,
    args: EditComment,
  ): Result<CommentResponse> = retrofitErrorHandler {
    api.editComment(generateHeaders(authorization, false), args.toEditComment())
  }.map { it.toCommentResponse() }

  override suspend fun deleteComment(
    authorization: String?,
    args: DeleteComment,
  ): Result<CommentResponse> =
    retrofitErrorHandler { api.deleteComment(generateHeaders(authorization, false), args) }
      .map { it.toCommentResponse() }

  override suspend fun savePost(authorization: String?, args: SavePost): Result<PostResponse> =
    retrofitErrorHandler { api.savePost(generateHeaders(authorization, false), args) }
      .map { it.toPostResponse() }

  override suspend fun markPostAsRead(
    authorization: String?,
    args: MarkPostAsRead,
  ): Result<SuccessResponse> =
    retrofitErrorHandler { api.markPostAsRead(generateHeaders(authorization, false), args) }

  override suspend fun saveComment(
    authorization: String?,
    args: SaveComment,
  ): Result<CommentResponse> =
    retrofitErrorHandler { api.saveComment(generateHeaders(authorization, false), args) }
      .map { it.toCommentResponse() }

  override suspend fun getComments(
    authorization: String?,
    args: GetComments,
    force: Boolean,
  ): Result<GetCommentsResponse> {
    val limit = args.limit
    val args = args.copy(
      max_depth = if (args.max_depth == null) {
        null
      } else {
        args.max_depth - 1
      },
    )
    val headers = generateHeaders(authorization = authorization, force = force)

    suspend fun getResult(): Result<ListCommentsResponse> {
      if (limit != null) {
        return retrofitErrorHandler {
          api.getComments(
            headers = headers,
            form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
          )
        }
      }

      val limit = 100
      val comments = mutableListOf<CommentView>()
      var page = 0
      while (true) {
        val result = retrofitErrorHandler {
          api.getComments(
            headers = headers,
            form = args.copy(page = page.toLemmyPageIndex(), limit = limit).serializeToMap(),
          )
        }

        if (result.isFailure) {
          return result
        }
        val cs = result.getOrThrow().comments
        comments.addAll(cs)

        if (cs.size < limit) {
          break
        }
        page++
      }

      return Result.success(ListCommentsResponse(comments))
    }

    val result = getResult()

    return result.map {
      GetCommentsResponse(
        it.comments.map { it.toCommentView() },
      )
    }
  }

  override suspend fun distinguishComment(
    authorization: String?,
    args: DistinguishComment,
  ): Result<CommentResponse> =
    retrofitErrorHandler { api.distinguishComment(generateHeaders(authorization, false), args) }
      .map { it.toCommentResponse() }

  override suspend fun removeComment(
    authorization: String?,
    args: RemoveComment,
  ): Result<CommentResponse> =
    retrofitErrorHandler { api.removeComment(generateHeaders(authorization, false), args) }
      .map { it.toCommentResponse() }

  override suspend fun getCommunity(
    authorization: String?,
    args: GetCommunity,
    force: Boolean,
  ): Result<GetCommunityResponse> = retrofitErrorHandler {
    api.getCommunity(
      headers = generateHeaders(authorization, force),
      form = args.serializeToMap(),
    )
  }.map {
    GetCommunityResponse(
      community_view = it.communityView.toCommunityView(),
      site = it.site?.toSite(),
      moderators = it.moderators.map { it.toCommunityModeratorView() },
      online = null,
      discussion_languages = it.discussionLanguages,
      default_post_language = null,
    )
  }

  override suspend fun createCommunity(
    authorization: String?,
    args: CreateCommunity,
  ): Result<CommunityResponse> = retrofitErrorHandler {
    api.createCommunity(
      headers = generateHeaders(authorization = authorization, force = false),
      createCommunity = args,
    )
  }.map { it.toCommunityResponse() }

  override suspend fun updateCommunity(
    authorization: String?,
    args: EditCommunity,
  ): Result<CommunityResponse> = retrofitErrorHandler {
    api.updateCommunity(
      headers = generateHeaders(authorization = authorization, force = false),
      editCommunity = args,
    )
  }.map { it.toCommunityResponse() }

  override suspend fun transferCommunity(
    authorization: String?,
    args: TransferCommunity,
  ): Result<CommunityResponse> = Result.failure(NotYetImplemented())

  override suspend fun deleteCommunity(
    authorization: String?,
    args: DeleteCommunity,
  ): Result<CommunityResponse> = retrofitErrorHandler {
    api.deleteCommunity(
      headers = generateHeaders(authorization, false),
      deleteCommunity = args,
    )
  }.map { it.toCommunityResponse() }

  override suspend fun getCommunityList(
    authorization: String?,
    args: ListCommunities,
    force: Boolean,
  ): Result<ListCommunitiesResponse> = retrofitErrorHandler {
    api.getCommunityList(
      headers = generateHeaders(authorization, force),
      form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }.map {
    ListCommunitiesResponse(
      it.communities.map { it.toCommunityView() },
    )
  }

  override suspend fun getPersonDetails(
    authorization: String?,
    args: GetPersonDetails,
    force: Boolean,
  ): Result<GetPersonDetailsResponse> = retrofitErrorHandler {
    api.getPersonDetails(
      generateHeaders(authorization = authorization, force = force),
      com.idunnololz.summit.api.dto.piefed.GetPersonDetails(
        personId = args.person_id?.toInt(),
        username = args.username,
        sort = args.sort?.toSortType(),
        page = args.page,
        limit = args.limit,
        communityId = args.community_id,
        savedOnly = args.saved_only,
        includeContent = args.include_content,
      ).serializeToMap(),
    )
  }.map {
    GetPersonDetailsResponse(
      person_view = it.personView.toPersonView(),
      comments = it.comments.map { it.toCommentView() },
      posts = it.posts.map { it.toPostView() },
      moderates = it.moderates.map { it.toCommunityModeratorView() },
    )
  }

  override suspend fun changePassword(
    authorization: String?,
    args: ChangePassword,
  ): Result<LoginResponse> = Result.failure(NotYetImplemented())
//    retrofitErrorHandler { api.changePassword(generateHeaders(authorization, false), args) }
//      .map { it.toLoginResponse() }

  override suspend fun getReplies(
    authorization: String?,
    args: GetReplies,
    force: Boolean,
  ): Result<GetRepliesResponse> = retrofitErrorHandler {
    api.getReplies(
      headers = generateHeaders(authorization, force),
      form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }.map { it.toGetRepliesResponse() }

  override suspend fun markCommentReplyAsRead(
    authorization: String?,
    args: MarkCommentReplyAsRead,
  ): Result<SuccessResponse> =
    retrofitErrorHandler { api.markCommentReplyAsRead(generateHeaders(authorization, false), args) }

  override suspend fun markPersonMentionAsRead(
    authorization: String?,
    args: MarkPersonMentionAsRead,
  ): Result<PersonMentionResponse> = retrofitErrorHandler {
    api.markPersonMentionAsRead(
      generateHeaders(authorization, false),
      args,
    )
  }

  override suspend fun markPrivateMessageAsRead(
    authorization: String?,
    args: MarkPrivateMessageAsRead,
  ): Result<PrivateMessageResponse> = retrofitErrorHandler {
    api.markPrivateMessageAsRead(
      generateHeaders(authorization, false),
      args,
    )
  }.map {
    PrivateMessageResponse(
      it.privateMessageView.toPrivateMessageView(),
    )
  }

  override suspend fun markAllAsRead(
    authorization: String?,
    args: MarkAllAsRead,
  ): Result<SuccessResponse> =
    retrofitErrorHandler { api.markAllAsRead(generateHeaders(authorization, false), args) }
      .map {
        SuccessResponse(
          true,
        )
      }

  override suspend fun getPersonMentions(
    authorization: String?,
    args: GetPersonMentions,
    force: Boolean,
  ): Result<GetPersonMentionsResponse> = retrofitErrorHandler {
    api.getPersonMentions(
      headers = generateHeaders(authorization, force),
      form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }
    .map { it.toGetPersonMentionsResponse() }

  override suspend fun getPrivateMessages(
    authorization: String?,
    args: GetPrivateMessages,
    force: Boolean,
  ): Result<PrivateMessagesResponse> = retrofitErrorHandler {
    if (args.creator_id != null) {
      api.getPrivateMessageConversation(
        headers = generateHeaders(authorization, force),
        form = GetPrivateMessageConversation(
          personId = args.creator_id,
          page = args.page?.toLemmyPageIndex(),
          limit = args.limit,
        ).serializeToMap(),
      )
    } else {
      api.getPrivateMessages(
        headers = generateHeaders(authorization, force),
        form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
      )
    }
  }.map {
    PrivateMessagesResponse(
      private_messages = it.privateMessages.map { it.toPrivateMessageView() },
    )
  }

  override suspend fun getPrivateMessageReports(
    authorization: String?,
    args: ListPrivateMessageReports,
    force: Boolean,
  ): Result<ListPrivateMessageReportsResponse> = retrofitErrorHandler {
    api.getPrivateMessageReports(
      headers = generateHeaders(authorization, force),
      form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }.map {
    ListPrivateMessageReportsResponse(
      private_message_reports = it.privateMessageReports.mapNotNull {
        it.toPrivateMessageReports()
      },
    )
  }

  override suspend fun createPrivateMessageReport(
    authorization: String?,
    args: CreatePrivateMessageReport,
  ): Result<PrivateMessageReportResponse> = retrofitErrorHandler {
    api.createPrivateMessageReport(
      generateHeaders(authorization, false),
      args,
    )
  }

  override suspend fun resolvePrivateMessageReport(
    authorization: String?,
    args: ResolvePrivateMessageReport,
  ): Result<PrivateMessageReportResponse> = retrofitErrorHandler {
    api.resolvePrivateMessageReport(generateHeaders(authorization, false), args)
  }

  override suspend fun getPostReports(
    authorization: String?,
    args: ListPostReports,
    force: Boolean,
  ): Result<ListPostReportsResponse> = retrofitErrorHandler {
    api.getPostReports(
      headers = generateHeaders(authorization, force),
      form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }.map {
    ListPostReportsResponse(
      post_reports = it.postReports.map { it.toPostReportView() },
    )
  }

  override suspend fun resolvePostReport(
    authorization: String?,
    args: ResolvePostReport,
  ): Result<PostReportResponse> =
    retrofitErrorHandler { api.resolvePostReport(generateHeaders(authorization, false), args) }
      .map {
        PostReportResponse(
          post_report_view = it.postReportView.toPostReportView(),
        )
      }

  override suspend fun getCommentReports(
    authorization: String?,
    args: ListCommentReports,
    force: Boolean,
  ): Result<ListCommentReportsResponse> = retrofitErrorHandler {
    api.getCommentReports(
      headers = generateHeaders(authorization, force),
      form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }
    .map {
      ListCommentReportsResponse(
        comment_reports = it.commentReports.map { it.toCommentReportView() },
      )
    }

  override suspend fun resolveCommentReport(
    authorization: String?,
    args: ResolveCommentReport,
  ): Result<CommentReportResponse> = retrofitErrorHandler {
    api.resolveCommentReport(
      generateHeaders(authorization, false),
      PutCommentReportResolveRequest(
        reportId = args.report_id,
        resolved = args.resolved,
      ),
    )
  }.map {
    CommentReportResponse(
      comment_report_view = it.commentReportView.toCommentReportView(),
    )
  }

  override suspend fun createPrivateMessage(
    authorization: String?,
    args: CreatePrivateMessage,
  ): Result<PrivateMessageResponse> =
    retrofitErrorHandler { api.createPrivateMessage(generateHeaders(authorization, false), args) }
      .map {
        PrivateMessageResponse(
          private_message_view = it.privateMessageView.toPrivateMessageView(),
        )
      }

  override suspend fun getUnreadCount(
    authorization: String?,
    args: GetUnreadCount,
    force: Boolean,
  ): Result<UnreadCount> = withContext(Dispatchers.IO) {
    val j1 = async {
      retrofitErrorHandler {
        api.getUnreadCount(generateHeaders(authorization, force), args.serializeToMap())
      }
    }
    val j2 = async {
      retrofitErrorHandler {
        api.getReportCount(generateHeaders(authorization, force), args.serializeToMap())
      }
    }
    val j3 = async {
      retrofitErrorHandler {
        api.getRegistrationApplicationsCount(
          generateHeaders(authorization, force),
          args.serializeToMap(),
        )
      }
    }

    val unreadCount = j1.await().getOrElse {
      if (it is ClientApiException) {
        GetUnreadCountResponse(
          replies = 0,
          mentions = 0,
          private_messages = 0,
        )
      } else {
        return@withContext Result.failure<UnreadCount>(it)
      }
    }
    val reportCount = j2.await().getOrElse {
      if (it is ClientApiException || it is NotYetImplemented) {
        GetReportCountResponse(
          community_id = null,
          comment_reports = 0,
          post_reports = 0,
          private_message_reports = 0,
        )
      } else {
        return@withContext Result.failure<UnreadCount>(it)
      }
    }
    val registrationCount = j3.await().getOrElse {
      if (it is ClientApiException || it is NotYetImplemented) {
        GetUnreadRegistrationApplicationCountResponse(
          registration_applications = 0,
        )
      } else {
        return@withContext Result.failure<UnreadCount>(it)
      }
    }

    val notificationCount =
      unreadCount.replies + unreadCount.mentions + unreadCount.private_messages

    Result.success(
      UnreadCount(
        notificationCount = notificationCount,
        registrationApplicationCount = registrationCount.registration_applications,
        pendingFollowCount = 0,
        reportCount =
        reportCount.comment_reports + reportCount.post_reports +
          (reportCount.private_message_reports ?: 0),

        mentions = unreadCount.mentions,
        privateMessages = unreadCount.private_messages,
        replies = unreadCount.replies,

        commentReports = reportCount.comment_reports,
        postReports = reportCount.post_reports,
        privateMessageReports = reportCount.private_message_reports,
      ),
    )
  }

  override suspend fun followCommunity(
    authorization: String?,
    args: FollowCommunity,
  ): Result<CommunityResponse> = retrofitErrorHandler {
    api.followCommunity(
      headers = generateHeaders(authorization, false),
      form = args,
    )
  }.map { it.toCommunityResponse() }

  override suspend fun banUserFromCommunity(
    authorization: String?,
    args: BanFromCommunity,
  ): Result<BanFromCommunityResponse> =
    retrofitErrorHandler { api.banUserFromCommunity(generateHeaders(authorization, false), args) }

  override suspend fun modUser(
    authorization: String?,
    args: AddModToCommunity,
  ): Result<AddModToCommunityResponse> =
    retrofitErrorHandler { api.modUser(generateHeaders(authorization, false), args) }
      .map {
        AddModToCommunityResponse(
          moderators = it.moderators.map { it.toCommunityModeratorView() },
        )
      }

  override suspend fun createPost(authorization: String?, args: CreatePost): Result<PostResponse> =
    retrofitErrorHandler {
      api.createPost(generateHeaders(authorization, false), args.toCreatePost())
    }.map { it.toPostResponse() }

  override suspend fun editPost(authorization: String?, args: EditPost): Result<PostResponse> =
    retrofitErrorHandler {
      api.editPost(generateHeaders(authorization, false), args.toEditPost())
    }.map { it.toPostResponse() }

  override suspend fun deletePost(authorization: String?, args: DeletePost): Result<PostResponse> =
    retrofitErrorHandler { api.deletePost(generateHeaders(authorization, false), args) }
      .map { it.toPostResponse() }

  override suspend fun featurePost(
    authorization: String?,
    args: FeaturePost,
  ): Result<PostResponse> =
    retrofitErrorHandler { api.featurePost(generateHeaders(authorization, false), args) }
      .map { it.toPostResponse() }

  override suspend fun lockPost(authorization: String?, args: LockPost): Result<PostResponse> =
    retrofitErrorHandler { api.lockPost(generateHeaders(authorization, false), args) }
      .map { it.toPostResponse() }

  override suspend fun removePost(authorization: String?, args: RemovePost): Result<PostResponse> =
    retrofitErrorHandler { api.removePost(generateHeaders(authorization, false), args) }
      .map { it.toPostResponse() }

  override suspend fun search(
    authorization: String?,
    args: Search,
    force: Boolean,
  ): Result<SearchResponse> = retrofitErrorHandler {
    api.search(
      headers = generateHeaders(authorization, force),
      form = args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }
    .map {
      SearchResponse(
        type_ = it.type.toSearchType(),
        comments = it.comments.map { it.toCommentView() },
        posts = it.posts.map { it.toPostView() },
        communities = it.communities.map { it.toCommunityView() },
        users = it.users.map { it.toPersonView() },
        nextCursor = null,
        prevCursor = null,
      )
    }

  override suspend fun getSiteMetadata(
    authorization: String?,
    args: GetSiteMetadata,
    force: Boolean,
  ): Result<GetSiteMetadataResponse> = retrofitErrorHandler {
    api.getSiteMetadata(generateHeaders(authorization, force), args.serializeToMap())
  }

  override suspend fun createCommentReport(
    authorization: String?,
    args: CreateCommentReport,
  ): Result<CommentReportResponse> =
    retrofitErrorHandler { api.createCommentReport(generateHeaders(authorization, false), args) }
      .map {
        CommentReportResponse(
          comment_report_view = it.commentReportView.toCommentReportView(),
        )
      }

  override suspend fun createPostReport(
    authorization: String?,
    args: CreatePostReport,
  ): Result<PostReportResponse> =
    retrofitErrorHandler { api.createPostReport(generateHeaders(authorization, false), args) }
      .map {
        PostReportResponse(
          post_report_view = it.postReportView.toPostReportView(),
        )
      }

  override suspend fun blockPerson(
    authorization: String?,
    args: BlockPerson,
  ): Result<BlockPersonResponse> = retrofitErrorHandler {
    api.blockPerson(generateHeaders(authorization, false), args)
  }.map {
    BlockPersonResponse(
      person_view = it.personView.toPersonView(),
      blocked = it.blocked,
    )
  }

  override suspend fun blockCommunity(
    authorization: String?,
    args: BlockCommunity,
  ): Result<BlockCommunityResponse> = retrofitErrorHandler {
    api.blockCommunity(generateHeaders(authorization, false), args)
  }.map {
    BlockCommunityResponse(
      community_view = it.communityView.toCommunityView(),
      blocked = it.blocked,
    )
  }

  override suspend fun blockInstance(
    authorization: String?,
    args: BlockInstance,
  ): Result<BlockInstanceResponse> = retrofitErrorHandler {
    api.blockInstance(generateHeaders(authorization, false), args)
  }.map {
    BlockInstanceResponse(
      blocked = it.blocked,
    )
  }

  override suspend fun saveUserSettings(
    authorization: String?,
    args: SaveUserSettings,
  ): Result<Unit> =
    retrofitErrorHandler { api.saveUserSettings(generateHeaders(authorization, false), args) }
      .map { }

  override suspend fun uploadImage(
    authorization: String?,
    url: String,
    fileName: String,
    imageIs: InputStream,
    mimeType: String?,
  ): Result<UploadImageResult> = retrofitErrorHandler {
    api.uploadImage(
      headers = generateHeaders(authorization = authorization, force = false),
      token = "jwt=$authorization",
      filePart = MultipartBody.Part.createFormData(
        name = "file",
        filename = fileName,
        body = imageIs.readBytes().toRequestBody(contentType = mimeType?.toMediaType()),
      ),
    )
  }.map {
    UploadImageResult(it.url)
  }

  override suspend fun resolveObject(
    authorization: String?,
    args: ResolveObject,
    force: Boolean,
  ): Result<ResolveObjectResponse> = retrofitErrorHandler {
    api.resolveObject(generateHeaders(authorization, force), args.serializeToMap())
  }.map {
    ResolveObjectResponse(
      comment = it.comment?.toCommentView(),
      post = it.post?.toPostView(),
      community = it.community?.toCommunityView(),
      person = it.person?.toPersonView(),
    )
  }

  override suspend fun banUserFromSite(
    authorization: String?,
    args: BanPerson,
  ): Result<BanPersonResponse> =
    retrofitErrorHandler { api.banUserFromSite(generateHeaders(authorization, false), args) }

  override suspend fun removeCommunity(
    authorization: String?,
    args: RemoveCommunity,
  ): Result<CommunityResponse> = retrofitErrorHandler {
    api.removeCommunity(
      headers = generateHeaders(authorization, false),
      form = args,
    )
  }.map { it.toCommunityResponse() }

  override suspend fun hideCommunity(
    authorization: String?,
    args: HideCommunity,
  ): Result<SuccessResponse> =
    retrofitErrorHandler { api.hideCommunity(generateHeaders(authorization, false), args) }

  override suspend fun purgePerson(
    authorization: String?,
    args: PurgePerson,
  ): Result<SuccessResponse> =
    retrofitErrorHandler { api.purgePerson(generateHeaders(authorization, false), args) }

  override suspend fun purgeCommunity(
    authorization: String?,
    args: PurgeCommunity,
  ): Result<SuccessResponse> =
    retrofitErrorHandler { api.purgeCommunity(generateHeaders(authorization, false), args) }

  override suspend fun purgePost(
    authorization: String?,
    args: PurgePost,
  ): Result<SuccessResponse> =
    retrofitErrorHandler { api.purgePost(generateHeaders(authorization, false), args) }

  override suspend fun purgeComment(
    authorization: String?,
    args: PurgeComment,
  ): Result<SuccessResponse> =
    retrofitErrorHandler { api.purgeComment(generateHeaders(authorization, false), args) }

  override suspend fun listRegistrationApplications(
    authorization: String?,
    args: ListRegistrationApplications,
    force: Boolean,
  ): Result<PagedResponseRegistrationApplicationView> = retrofitErrorHandler {
    api.listRegistrationApplications(generateHeaders(authorization, force), args.serializeToMap())
  }.map {
    PagedResponseRegistrationApplicationView(
      items = it.registrations.map { it.toUserRegistration(instance) },
      prevPage = null,
      nextPage = null,
    )
  }

  override suspend fun approveRegistrationApplication(
    authorization: String?,
    args: ApproveRegistrationApplication,
  ): Result<Unit> = retrofitErrorHandler {
    api.approveRegistrationApplication(
      headers = generateHeaders(authorization, false),
      form = RegistrationApproveRequest(
        args.approve,
        args.id,
      ),
    )
  }

  override suspend fun getModLogs(
    authorization: String?,
    args: GetModlog,
    force: Boolean,
  ): Result<GetModlogResponse> = retrofitErrorHandler {
    api.getModLogs(
      generateHeaders(authorization, force),
      args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }.map {
    val events = com.idunnololz.summit.api.dto.lemmy.GetModlogResponse(
      removed_posts = it.removedPosts.mapNotNull { it.toModRemovePostView() },
      locked_posts = it.lockedPosts.mapNotNull { it.toModLockPostView() },
      featured_posts = it.featuredPosts.mapNotNull { it.toModFeaturePostView() },
      removed_comments = it.removedComments.mapNotNull { it.toModRemoveCommentView() },
      removed_communities = it.removedCommunities.mapNotNull { it.toModRemoveCommunityView() },
      banned_from_community = it.bannedFromCommunity.mapNotNull {
        it.toModBanFromCommunityView()
      },
      banned = it.banned.mapNotNull { it.toModBanView() },
      added_to_community = it.addedToCommunity.mapNotNull { it.toModAddCommunityView() },
      transferred_to_community = it.transferredToCommunity.mapNotNull {
        it.toModTransferCommunityView()
      },
      added = it.added.mapNotNull { it.toModAddView() },
      admin_purged_persons = it.adminPurgedPersons.mapNotNull { it.toAdminPurgePersonView() },
      admin_purged_communities = it.adminPurgedCommunities.map { it.toAdminPurgeCommunityView() },
      admin_purged_posts = it.adminPurgedPosts.mapNotNull { it.toAdminPurgePostView() },
      admin_purged_comments = it.adminPurgedComments.mapNotNull { it.toAdminPurgeCommentView() },
      hidden_communities = it.hiddenCommunities.mapNotNull { it.toModHideCommunityView() },
    ).toModEvents()

    GetModlogResponse(
      modEvents = events,
      nextPage = null,
      prevPage = null,
    )
  }

  override suspend fun register(args: Register): Result<LoginResponse> =
    Result.failure(NotYetImplemented())
//    retrofitErrorHandler { api.register(generateHeaders(null, false), args) }
//      .map { it.toLoginResponse() }

  override suspend fun getCaptcha(): Result<GetCaptchaResponse> =
    retrofitErrorHandler { api.getCaptcha(generateHeaders(null, false)) }

  override suspend fun listMedia(
    authorization: String?,
    args: ListMedia,
    force: Boolean,
  ): Result<ListMediaResponse> = retrofitErrorHandler {
    api.listMedia(
      generateHeaders(authorization, force),
      args.copy(page = args.page?.toLemmyPageIndex()).serializeToMap(),
    )
  }

  override suspend fun federatedInstances(
    authorization: String?,
    force: Boolean,
  ): Result<FederatedInstances> = retrofitErrorHandler {
    api.federatedInstances(generateHeaders(authorization, force))
  }.map { response ->
    FederatedInstances(
      linked = response.federatedInstances?.linked?.map { it.toInstance() } ?: listOf(),
      allowed = response.federatedInstances?.allowed?.map { it.toInstance() } ?: listOf(),
      blocked = response.federatedInstances?.blocked?.map { it.toInstance() } ?: listOf(),
    )
  }

  override suspend fun deleteMedia(authorization: String?, args: DeleteImage): Result<Unit> =
    Result.failure(NotYetImplemented())
}
