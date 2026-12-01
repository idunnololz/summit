package com.idunnololz.summit.lemmy.utils.mentions

import android.graphics.Rect
import android.text.Editable
import android.text.Layout
import android.view.Gravity
import android.widget.EditText
import androidx.appcompat.widget.PopupMenu
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.updateLayoutParams
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.idunnololz.summit.R
import com.idunnololz.summit.api.AccountAwareLemmyClient
import com.idunnololz.summit.api.dto.lemmy.CommunityView
import com.idunnololz.summit.api.dto.lemmy.ListingType
import com.idunnololz.summit.api.dto.lemmy.PersonView
import com.idunnololz.summit.api.dto.lemmy.SearchType
import com.idunnololz.summit.api.dto.lemmy.SortType
import com.idunnololz.summit.api.utils.fullName
import com.idunnololz.summit.emoji.InstanceEmoji
import com.idunnololz.summit.emoji.InstanceEmojisManager
import com.idunnololz.summit.lemmy.toCommunityRef
import com.idunnololz.summit.lemmy.toPersonRef
import com.idunnololz.summit.models.SearchResponse
import com.idunnololz.summit.util.AnimationsHelper
import com.idunnololz.summit.util.LinkUtils
import com.idunnololz.summit.view.CustomTextInputEditText
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import info.debatty.java.stringsimilarity.NGram
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "MentionsController"

/**
 * This class should live no longer than the view.
 */
class MentionsController @AssistedInject constructor(
  @Assisted private val lifecycleOwner: LifecycleOwner,
  @Assisted private val editText: CustomTextInputEditText,
  private val apiClient: AccountAwareLemmyClient,
  private val mentionsAdapterFactory: MentionsResultAdapter.Factory,
  private val animationsHelper: AnimationsHelper,
  private val instanceEmojisManager: InstanceEmojisManager,
) {
  @AssistedFactory
  interface Factory {
    fun create(
      lifecycleOwner: LifecycleOwner,
      editText: CustomTextInputEditText,
    ): MentionsController
  }

  private val mentionsAutoCompleteRepository = MentionsAutoCompleteRepository(
    lifecycleOwner.lifecycleScope,
    apiClient,
    instanceEmojisManager,
  )

  private var currentQueryPopupWindow: MentionsAutoCompletePopupWindow? = null

  init {
    mentionsAutoCompleteRepository.queryResult.observe(lifecycleOwner) {
      it ?: return@observe

      if (editText.isFocused) {
        showPopupWindow(editText, it)
      }
    }
  }

  fun setup() {
    editText.handleMentions()
  }

  private fun CustomTextInputEditText.handleMentions() {
    selectionChangedListener = a@{
      val cursorPosition = selectionStart

      if (selectionEnd != cursorPosition) {
        return@a
      }

      val query = extractQueryIfExists(text, cursorPosition)

      if (query != null) {
        mentionsAutoCompleteRepository.submitQuery(query)
      } else {
        if (hideQueryPopup()) {
          mentionsAutoCompleteRepository.resetQuery()
        }
      }
    }
  }

  /**
   * @return true if the popup is hidden. False is the popup was not showing and this was a no-op.
   */
  private fun hideQueryPopup(): Boolean {
    if (currentQueryPopupWindow?.isShowing == true) {
      currentQueryPopupWindow?.dismiss()
      currentQueryPopupWindow = null

      return true
    }
    return false
  }

  private fun extractQueryIfExists(text: Editable?, cursorPosition: Int): QueryTrigger? {
    text ?: return null

    var position = cursorPosition - 1
    while (true) {
      if (position == -1) break

      if (position >= text.length) {
        position--
        continue
      }

      val char = text[position]

      if (char.isWhitespace()) break

      if (char == '!' || char == '@') {
        // mention detected!

        val lookAhead = text.getOrNull(position - 1)

        if (lookAhead == null || lookAhead.isWhitespace()) {
          return QueryTrigger(
            type = QueryType.CommunityOrPerson,
            rawQuery = text.substring(position, cursorPosition),
            position = position,
          )
        }
      } else if (char == ':') {
        // emoji

        val lookAhead = text.getOrNull(position - 1)

        if (lookAhead == null || lookAhead.isWhitespace()) {
          return QueryTrigger(
            type = QueryType.Emoji,
            rawQuery = text.substring(position, cursorPosition),
            position = position,
          )
        }
      }

      position--
    }
    return null
  }

  private fun showPopupWindow(anchor: EditText, queryResult: QueryResult) {
    if (queryResult.results.isEmpty()) {
      hideQueryPopup()
      return
    }

    if (currentQueryPopupWindow?.isShowing == true) {
      currentQueryPopupWindow?.adapter?.setItems(queryResult.results) {
        currentQueryPopupWindow?.binding?.recyclerView?.scrollToPosition(0)
        editText.post {
          currentQueryPopupWindow?.apply {
            update()
          }
        }
      }
      return
    }

    val popupMargin = 0 // margin is built into the background
    val backgroundPadding = anchor.context.resources.getDimensionPixelSize(R.dimen.padding) * 2

    fun onItemSelected(queryTrigger: QueryTrigger, text: String) {
      val position = queryTrigger.position
      try {
        editText.text?.replace(
          position,
          position + queryTrigger.rawQuery.length,
          "$text ",
        )
      } catch (_: Exception) {
      }
    }

    currentQueryPopupWindow = MentionsAutoCompletePopupWindow(
      context = anchor.context,
      adapterFactory = mentionsAdapterFactory,
      animationsHelper = animationsHelper,
      onItemSelected = { resultItem, text -> onItemSelected(resultItem.queryTrigger, text) },
      onItemLongClick = { resultItem, view ->
        PopupMenu(
          anchor.context,
          view,
          Gravity.NO_GRAVITY,
          0,
          R.style.MentionsPopupMenu,
        )
          .apply {
            menu.add(0, R.id.insert_link, 0, R.string.insert_link)

            setOnMenuItemClickListener {
              when (it.itemId) {
                R.id.insert_link -> {
                  val t = when (resultItem) {
                    is CommunityResultItem -> {
                      val link = LinkUtils.getLinkForCommunity(
                        resultItem.communityView.community.toCommunityRef(),
                      )
                      val text =
                        "${resultItem.mentionPrefix}${resultItem.communityView.community.fullName}"
                      "[$text]($link)"
                    }
                    is PersonResultItem -> {
                      val link = LinkUtils.getLinkForPerson(
                        resultItem.personView.person.toPersonRef(),
                      )
                      val text =
                        "${resultItem.mentionPrefix}${resultItem.personView.person.fullName}"
                      "[$text]($link)"
                    }
                    is EmojiResultItem -> {
                      "[${resultItem.emoji.shortcode}](${resultItem.emoji.imageUrl})"
                    }
                  }

                  onItemSelected(resultItem.queryTrigger, t)
                }
              }
              true
            }
          }
          .show()
      },
    ).apply {
      adapter.setItems(queryResult.results) {
        currentQueryPopupWindow?.binding?.recyclerView?.scrollToPosition(0)
        binding.root.post {
          currentQueryPopupWindow?.apply {
            update()
          }
        }
      }
    }.also { popupWindow ->
      val anchorPos = IntArray(2).apply {
        anchor.getLocationOnScreen(this)
      }
      val pos = anchor.selectionStart
      val layout: Layout = anchor.layout
      val line: Int = layout.getLineForOffset(pos)
      val lineTop = layout.getLineTop(line)
      val lineBottom = layout.getLineBottom(line)
      val lineHeight = lineBottom - lineTop

      val visibleDisplayFrame = Rect()
      var bottomInset = 0
      requireNotNull(editText.rootView).apply {
        getWindowVisibleDisplayFrame(visibleDisplayFrame)
        bottomInset = editText.rootView.height - visibleDisplayFrame.bottom
      }

      val yOffset = lineTop + anchorPos[1] + anchor.paddingTop

      val distanceToBottom = visibleDisplayFrame.bottom - yOffset
      val distanceToTop: Int = yOffset - visibleDisplayFrame.top

      // anchorPos[1] is distance from anchor to top of screen
      val maxHeight =
        max(distanceToBottom.toDouble(), distanceToTop.toDouble()).toInt()

//            popupWindow.height = returnedHeight
      popupWindow.binding.cardView.updateLayoutParams<ConstraintLayout.LayoutParams> {
        matchConstraintMaxHeight = maxHeight - popupMargin - backgroundPadding
      }

      if (distanceToBottom > distanceToTop) {
        popupWindow.showAtLocation(
          editText.rootView,
          Gravity.TOP,
          0,
          yOffset + lineHeight + popupMargin,
        )
      } else {
        popupWindow.showAtLocation(
          editText.rootView,
          Gravity.BOTTOM,
          0,
//                    (getMainActivity()?.insets?.value?.imeHeight ?: 0) +
          bottomInset + (visibleDisplayFrame.bottom - (yOffset)) + popupMargin,
        )
      }
    }
  }
}

@OptIn(FlowPreview::class)
class MentionsAutoCompleteRepository(
  private val coroutineScope: CoroutineScope,
  private val apiClient: AccountAwareLemmyClient,
  private val instanceEmojisManager: InstanceEmojisManager,
) {

  private val queryTriggerFlow = MutableSharedFlow<QueryTrigger?>()
  private var queryJob: Job? = null
  private val trigram = NGram(3)

  private val internalResult = MutableStateFlow<QueryResult?>(null)

  private val queryContext = Dispatchers.Default.limitedParallelism(1)

  internal val queryResult = MutableLiveData<QueryResult?>()

  init {
    coroutineScope.launch(queryContext) {
      queryTriggerFlow
        .debounce(100)
        .collect {
          doQuery(it)
        }
    }
    coroutineScope.launch {
      internalResult.collect { result ->
        withContext(Dispatchers.Main) {
          queryResult.value = result
        }
      }
    }
  }

  private suspend fun doQuery(queryTrigger: QueryTrigger?) = withContext(queryContext) a@{
    if (queryTrigger == null) {
      internalResult.emit(null)
      return@a
    }

    val queryString = queryTrigger.rawQuery

    if (queryString.length == 1) {
      internalResult.emit(
        QueryResult(
          results = listOf(),
          fullQuery = "",
          nameQuery = "",
          instanceQuery = "",
          originalQueryTrigger = queryTrigger,
          isLoading = false,
          isQueryBlank = true,
        ),
      )
      return@a
    }

    when (queryTrigger.type) {
      QueryType.Emoji -> runEmojiQuery(queryTrigger)
      QueryType.CommunityOrPerson -> runCommunityOrPersonQuery(queryTrigger)
    }
  }

  private suspend fun runEmojiQuery(queryTrigger: QueryTrigger) {
    val queryPrefix = queryTrigger.queryPrefix
    val actualQuery = queryTrigger.actualQuery

    val results = instanceEmojisManager.queryEmojis(queryTrigger.actualQuery)
      .sortedBy {
        trigram.distance(
          it.shortcode,
          actualQuery,
        )
      }
      .map {
        EmojiResultItem(
          it.shortcode,
          0.0,
          queryTrigger,
          it,
        )
      }

    internalResult.emit(
      QueryResult(
        results = results,
        fullQuery = actualQuery,
        nameQuery = "",
        instanceQuery = "",
        originalQueryTrigger = queryTrigger,
        isLoading = false,
        isQueryBlank = false,
      ),
    )
  }

  private suspend fun runCommunityOrPersonQuery(queryTrigger: QueryTrigger) {
    val queryPrefix = queryTrigger.queryPrefix
    val actualQuery = queryTrigger.actualQuery
    val tokens = actualQuery.split("@")
    val nameQuery = tokens[0]
    val instanceQuery = tokens.getOrElse(1) { "" }

    val currentResult = withContext(Dispatchers.Main) {
      internalResult.value
    }

    if (currentResult != null) {
      if (actualQuery == currentResult.fullQuery) {
        return
      }
      internalResult.emit(currentResult.copy(isLoading = true))
    }
    queryJob?.cancel()
    queryJob = coroutineScope.launch a@{
      coroutineScope {
        val results = if (currentResult?.nameQuery == nameQuery) {
          currentResult.results
        } else {
          val communityQuery: Deferred<Result<SearchResponse>> = async(Dispatchers.IO) {
            apiClient
              .searchWithRetry(
                sortType = SortType.TopMonth,
                listingType = ListingType.All,
                searchType = SearchType.Communities,
                query = nameQuery,
                limit = 10,
              )
          }
          val personQuery = async(Dispatchers.IO) {
            apiClient
              .searchWithRetry(
                sortType = SortType.TopMonth,
                listingType = ListingType.All,
                searchType = SearchType.Users,
                query = nameQuery,
                limit = 10,
              )
          }

          val results = mutableListOf<ResultItem>()

          listOf(
            communityQuery.await(),
            personQuery.await(),
          ).forEach {
            it
              .onSuccess {
                it.communities.mapTo(results) {
                  CommunityResultItem(
                    communityView = it,
                    mentionPrefix = queryPrefix,
                    sortKey = it.community.fullName,
                    popularityValue = min(it.counts.users_active_month / 10_000.0, 1.0),
                    queryTrigger = queryTrigger,
                  )
                }
                it.users.mapTo(results) {
                  PersonResultItem(
                    personView = it,
                    mentionPrefix = queryPrefix,
                    sortKey = it.person.fullName,
                    bio = it.person.bio?.take(100),
                    popularityValue = 0.0,
                    queryTrigger = queryTrigger,
                  )
                }
              }
              .onFailure {
                // do nothing...
              }
          }

          results
        }

        internalResult.emit(
          QueryResult(
            results = results.sortedBy {
              trigram.distance(
                it.sortKey,
                actualQuery,
              ) * 0.5 + (0.5 - it.popularityValue * 0.5)
            },
            fullQuery = actualQuery,
            nameQuery = nameQuery,
            instanceQuery = instanceQuery,
            originalQueryTrigger = queryTrigger,
            isLoading = false,
            isQueryBlank = false,
          ),
        )
      }
    }
  }

  internal fun submitQuery(queryTrigger: QueryTrigger) {
    coroutineScope.launch(Dispatchers.Default) {
      queryTriggerFlow.emit(queryTrigger)
    }
  }

  fun resetQuery() {
    coroutineScope.launch(Dispatchers.Default) {
      queryTriggerFlow.emit(null)
    }
  }
}

internal data class QueryResult(
  val results: List<MentionsAutoCompleteItem>,
  /**
   * Eg. "a@b.com"
   */
  val fullQuery: String,
  /**
   * Eg. "a"
   */
  val nameQuery: String,
  /**
   * Eg. "b.com"
   */
  val instanceQuery: String,
  val originalQueryTrigger: QueryTrigger,
  val isLoading: Boolean,
  val isQueryBlank: Boolean,
)

sealed interface MentionsAutoCompleteItem {
  val sortKey: String

  /**
   * Between 0 (unpopular) and 1 (popular)
   */
  val popularityValue: Double
}

data object EmptyItem : MentionsAutoCompleteItem {
  override val sortKey: String
    get() = ""

  override val popularityValue: Double
    get() = 0.0
}

sealed interface ResultItem : MentionsAutoCompleteItem {
  val queryTrigger: QueryTrigger
}

internal data class CommunityResultItem(
  override val sortKey: String,
  override val popularityValue: Double,
  val mentionPrefix: String,
  val communityView: CommunityView,
  override val queryTrigger: QueryTrigger,
) : ResultItem

internal data class PersonResultItem(
  override val sortKey: String,
  override val popularityValue: Double,
  val mentionPrefix: String,
  val personView: PersonView,
  val bio: String?,
  override val queryTrigger: QueryTrigger,
) : ResultItem

internal data class EmojiResultItem(
  override val sortKey: String,
  override val popularityValue: Double,
  override val queryTrigger: QueryTrigger,
  val emoji: InstanceEmoji,
) : ResultItem
