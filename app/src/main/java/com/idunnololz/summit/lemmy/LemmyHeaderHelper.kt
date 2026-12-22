package com.idunnololz.summit.lemmy

import android.content.Context
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.text.LineBreaker
import android.os.Build
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.idunnololz.summit.R
import com.idunnololz.summit.api.dto.lemmy.CommentView
import com.idunnololz.summit.api.dto.lemmy.Person
import com.idunnololz.summit.api.utils.fullName
import com.idunnololz.summit.api.utils.instance
import com.idunnololz.summit.api.utils.isSpoiler
import com.idunnololz.summit.lemmy.userTags.UserTagsManager
import com.idunnololz.summit.lemmy.utils.upvotePercentage
import com.idunnololz.summit.links.LinkContext
import com.idunnololz.summit.links.LinkResolver
import com.idunnololz.summit.localTracking.person.PersonTracker
import com.idunnololz.summit.models.PostView
import com.idunnololz.summit.preferences.GlobalSettings
import com.idunnololz.summit.preferences.OpTagStyleIds
import com.idunnololz.summit.preferences.Preferences
import com.idunnololz.summit.settings.misc.DisplayInstanceOptions
import com.idunnololz.summit.spans.CenteredImageSpan
import com.idunnololz.summit.spans.HorizontalDividerSpan
import com.idunnololz.summit.spans.RoundedBackgroundSpan
import com.idunnololz.summit.util.CustomLinkMovementMethod
import com.idunnololz.summit.util.DefaultLinkLongClickListener
import com.idunnololz.summit.util.LinkUtils
import com.idunnololz.summit.util.PrettyPrintUtils
import com.idunnololz.summit.util.Utils
import com.idunnololz.summit.util.ext.appendLink
import com.idunnololz.summit.util.ext.getColorCompat
import com.idunnololz.summit.util.ext.getColorFromAttribute
import com.idunnololz.summit.util.ext.spToPx
import com.idunnololz.summit.view.LemmyHeaderView
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject

class LemmyHeaderHelper @AssistedInject constructor(
  @Assisted private val context: Context,
  private val userTagsManager: UserTagsManager,
  private val preferences: Preferences,
  private val linkResolver: LinkResolver,
  private val personTracker: PersonTracker,
) {

  @AssistedFactory
  interface Factory {
    fun create(context: Context): LemmyHeaderHelper
  }

  companion object {
    private const val TAG = "LemmyHeaderHelper"

    const val NEW_PERSON_DURATION = 30 * 24 * 60 * 60 * 1000L

    const val SEPARATOR = " ● "

    val condensedTypeface: Typeface by lazy {
      Typeface.create("sans-serif-condensed", Typeface.NORMAL)
    }
  }

  private val unimportantColor: Int = ContextCompat.getColor(context, R.color.colorTextFaint)
  private val regularColor: Int = ContextCompat.getColor(context, R.color.colorText)
  private val accentColor: Int = ContextCompat.getColor(context, R.color.colorAccent)
  private val infoColor: Int = ContextCompat.getColor(context, R.color.style_blue_gray)
  private val criticalWarningColor: Int = ContextCompat.getColor(context, R.color.style_red)
  private val modColor: Int = context.getColorCompat(R.color.style_green)
  private val newPersonColor: Int = context.getColorCompat(R.color.style_amber)
  private val adminColor: Int = context.getColorCompat(R.color.style_red)
  private val savedColor: Int = context.getColorCompat(R.color.style_blue)
  private val emphasisColor: Int = context.getColorCompat(R.color.colorTextTitle)
  private val whiteTextColor: Int = context.getColorCompat(R.color.white97)
  private val blackTextColor: Int = context.getColorCompat(R.color.black97)
  private val colorSecondary: Int = context.getColorFromAttribute(
    com.google.android.material.R.attr.colorSecondary,
  )
  private val colorOnSecondary: Int = context.getColorFromAttribute(
    com.google.android.material.R.attr.colorOnSecondary,
  )
  private val botLabelColor: Int = context.getColorFromAttribute(
    com.google.android.material.R.attr.colorTertiaryContainer,
  )
  private val botLabelTextColor: Int = context.getColorFromAttribute(
    com.google.android.material.R.attr.colorOnTertiaryContainer,
  )

  fun populateHeaderSpan(
    lemmyHeaderView: LemmyHeaderView,
    postView: PostView,
    instance: String,
    onPageClick: (url: String, PageRef) -> Unit,
    onLinkClick: (url: String, text: String, linkContext: LinkContext) -> Unit,
    onLinkLongClick: (url: String, text: String) -> Unit,
    displayInstanceStyle: Int,
    showUpvotePercentage: Boolean,
    useMultilineHeader: Boolean,
    wrapHeader: Boolean,
    isCurrentUser: Boolean,
    showEditedDate: Boolean,
    useCondensedTypeface: Boolean,
    postHeaderInfo: PostHeaderInfo,
    listAuthor: Boolean = true,
    listCommunity: Boolean = true,
  ) {
    var currentTextView = lemmyHeaderView.textView1

    val context = lemmyHeaderView.context
    var sb = SpannableStringBuilder()

    fun iconSize() = // Use SP since the icons are inline with text.
      context.spToPx(lemmyHeaderView.textSize * 1.33f).toInt()

    if (useCondensedTypeface) {
      lemmyHeaderView.setTypeface(condensedTypeface)
    } else {
      lemmyHeaderView.setTypeface(Utils.defaultTypeface)
    }

    if (isCurrentUser) {
      sb.appendSeparatorIfNeeded()

      val s = sb.length
      sb.append(context.getString(R.string.you))
      val e = sb.length
      sb.setSpan(
        RoundedBackgroundSpan(backgroundColor = infoColor, textColor = whiteTextColor),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
      sb.append(" ")
    }

    if (postView.post.nsfw) {
      sb.appendSeparatorIfNeeded()

      val s = sb.length
      sb.append(context.getString(R.string.nsfw))
      val e = sb.length
      sb.setSpan(
        RoundedBackgroundSpan(criticalWarningColor, emphasisColor),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }

    if (postView.isSpoiler) {
      sb.appendSeparatorIfNeeded()

      val s = sb.length
      sb.append(context.getString(R.string.spoiler))
      val e = sb.length
      sb.setSpan(
        RoundedBackgroundSpan(colorSecondary, colorOnSecondary),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }

    if (postView.saved) {
      sb.appendSeparatorIfNeeded()
      val d = Utils.tint(
        context = context,
        res = R.drawable.baseline_bookmark_24,
        color = context.getColorCompat(R.color.style_blue),
      )
      val size: Int = iconSize()
      d.setBounds(0, 0, size, size)
      val s = sb.length
      sb.append("  ")
      val e = sb.length
      sb.setSpan(
        CenteredImageSpan(d),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }

    if (postView.post.removed || postView.post.deleted) {
      sb.appendSeparatorIfNeeded()
      val d = Utils.tint(
        context = context,
        res = R.drawable.baseline_delete_24,
        color = context.getColorCompat(R.color.style_red),
      )
      val size: Int = iconSize()
      d.setBounds(0, 0, size, size)
      val s = sb.length
      sb.append("  ")
      val e = sb.length
      sb.setSpan(
        CenteredImageSpan(d),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }

    if (postView.post.featured_local || postView.post.featured_community) {
      sb.appendSeparatorIfNeeded()
      val d = Utils.tint(
        context = context,
        res = R.drawable.baseline_push_pin_24,
        color = context.getColorCompat(R.color.style_green),
      )
      val size: Int = iconSize()
      d.setBounds(0, 0, size, size)
      val s = sb.length
      sb.append("  ")
      val e = sb.length
      sb.setSpan(
        CenteredImageSpan(d),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }
    if (postView.post.locked) {
      sb.appendSeparatorIfNeeded()
      val d = Utils.tint(
        context = context,
        res = R.drawable.outline_lock_24,
        color = context.getColorCompat(R.color.style_amber),
      )
      val size: Int = iconSize()
      d.setBounds(0, 0, size, size)
      val s = sb.length
      sb.append("  ")
      val e = sb.length
      sb.setSpan(
        CenteredImageSpan(d),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }

    var authorListed = false
    fun listAuthor() {
      if (authorListed) { // don't list the author multiple times
        return
      }

      authorListed = true
      sb.appendSeparatorIfNeeded()

      val displayFullName = when (displayInstanceStyle) {
        DisplayInstanceOptions.NeverDisplayInstance -> {
          false
        }
        DisplayInstanceOptions.OnlyDisplayNonLocalInstances -> {
          instance != postView.creator.instance
        }
        DisplayInstanceOptions.AlwaysDisplayInstance -> {
          true
        }
        else -> false
      }

      val s = sb.length
      if (displayFullName) {
        sb.appendNameWithInstance(
          context = context,
          name = LemmyUtils.formatAuthor(
            if (preferences.preferUserDisplayName) {
              postView.creator.display_name ?: postView.creator.name
            } else {
              postView.creator.name
            },
          ),
          instance = postView.creator.instance,
          url = LinkUtils.getLinkForPerson(postView.creator.instance, postView.creator.name),
        )
      } else {
        sb.appendLink(
          text = LemmyUtils.formatAuthor(
            if (preferences.preferUserDisplayName) {
              postView.creator.display_name ?: postView.creator.name
            } else {
              postView.creator.name
            },
          ),
          url = LinkUtils.getLinkForPerson(postView.creator.instance, postView.creator.name),
        )
      }
      val e = sb.length

      sb.appendPronounsIfAvailable(
        context = context,
        pronouns = if (preferences.showPronounsIfAvailable) {
          postView.creator.pronouns
        } else {
          null
        },
      )

      if (postView.creator_is_admin == true) {
        sb.setSpan(
          ForegroundColorSpan(adminColor),
          s,
          e,
          Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
        sb.setSpan(
          StyleSpan(Typeface.BOLD),
          s,
          e,
          Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
      } else if (postView.creator_is_moderator == true) {
        sb.setSpan(
          ForegroundColorSpan(modColor),
          s,
          e,
          Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
        sb.setSpan(
          StyleSpan(Typeface.BOLD),
          s,
          e,
          Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
      } else {
        sb.setSpan(
          ForegroundColorSpan(unimportantColor),
          s,
          e,
          Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
      }

      if (postView.creator_banned_from_community) {
        sb.setSpan(
          StrikethroughSpan(),
          s,
          e,
          Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
      }

      sb.appendPersonScore(postView.creator.id, isCurrentUser)

      sb.appendNewUserWarningIfNeeded(postHeaderInfo)
      sb.appendBotAccountTagIfNeeded(postView.creator)

      if (postHeaderInfo.isAuthorCakeDay) {
        sb.appendSeparatorIfNeeded()
        val d = Utils.tint(
          context = context,
          res = R.drawable.outline_cake_24,
          color = context.getColorCompat(R.color.style_blue),
        )
        val size: Int = iconSize()
        d.setBounds(0, 0, size, size)
        val s = sb.length
        sb.append("  ")
        val e = sb.length
        sb.setSpan(
          CenteredImageSpan(d),
          s,
          e,
          Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
      }

      val tag = userTagsManager.getUserTag(postView.creator.fullName)
      if (tag != null) {
        sb.append(" ")
        val s = sb.length
        sb.append(tag.tagName)
        val e = sb.length
        sb.append(" ") // used to prevent layout issues

        sb.setSpan(
          RoundedBackgroundSpan(tag.fillColor, tag.borderColor),
          s,
          e,
          Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
      }
    }

    if (listCommunity) {
      sb.appendSeparatorIfNeeded()

      val postInstance = postView.community.instance
      val displayFullName = when (displayInstanceStyle) {
        DisplayInstanceOptions.NeverDisplayInstance -> {
          false
        }

        DisplayInstanceOptions.OnlyDisplayNonLocalInstances -> {
          instance != postInstance
        }

        DisplayInstanceOptions.AlwaysDisplayInstance -> {
          true
        }

        else -> false
      }

      if (displayFullName) {
        sb.appendNameWithInstance(
          context = context,
          name = if (preferences.preferCommunityDisplayName) {
            postView.community.title
              ?: postView.community.name
          } else {
            postView.community.name
          },
          instance = postInstance,
          url = LinkUtils.getLinkForCommunity(postView.community.toCommunityRef()),
        )
      } else {
        sb.appendLink(
          if (preferences.preferCommunityDisplayName) {
            postView.community.title
              ?: postView.community.name
          } else {
            postView.community.name
          },
          LinkUtils.getLinkForCommunity(postView.community.toCommunityRef()),
        )
      }
    } else {
      listAuthor()
    }

    sb.appendSeparatorIfNeeded()
    sb.append(postHeaderInfo.publishedTsString)

    if (showEditedDate && postHeaderInfo.editedTsString != null) {
      sb.append(" (${postHeaderInfo.editedTsString})")
    }

    if (wrapHeader) {
//            currentTextView.setSingleLineAvoidingRelayout(false)
      if (currentTextView.maxLines != 2) {
        currentTextView.maxLines = 2
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        currentTextView.breakStrategy = LineBreaker.BREAK_STRATEGY_SIMPLE
      }
      currentTextView.isSingleLine = false
    } else {
      currentTextView.isSingleLine = true
    }

    if (useMultilineHeader) {
      currentTextView.movementMethod = makeMovementMethod(
        instance = instance,
        onPageClick = onPageClick,
        onLinkClick = onLinkClick,
        onLinkLongClick = onLinkLongClick,
      )
      currentTextView.text = sb
//            currentTextView.setSingleLineAvoidingRelayout(true)
      lemmyHeaderView.multiline = true

      currentTextView = lemmyHeaderView.textView2
      sb = SpannableStringBuilder()

      if (wrapHeader) {
        currentTextView.isSingleLine = false
        currentTextView.maxLines = 2
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          currentTextView.breakStrategy = LineBreaker.BREAK_STRATEGY_SIMPLE
        }
      } else {
        currentTextView.isSingleLine = true
      }
    } else {
      lemmyHeaderView.multiline = false
    }

    if (listAuthor) {
      listAuthor()
    }
    if (showUpvotePercentage) {
      sb.appendSeparatorIfNeeded()
      sb.appendUpvotePercent(postView.upvotePercentage)
    }

    currentTextView.text = sb
    currentTextView.movementMethod = makeMovementMethod(
      instance = instance,
      onPageClick = onPageClick,
      onLinkClick = onLinkClick,
      onLinkLongClick = onLinkLongClick,
    )
  }

  fun populateHeaderSpan(
    headerContainer: LemmyHeaderView,
    commentView: CommentView,
    instance: String,
    score: Int?,
    onPageClick: (url: String, PageRef) -> Unit,
    onLinkClick: (url: String, text: String, linkContext: LinkContext) -> Unit,
    onLinkLongClick: (url: String, text: String) -> Unit,
    displayInstanceStyle: Int,
    showUpvotePercentage: Boolean,
    useMultilineHeader: Boolean,
    isCurrentUser: Boolean,
    showEditedDate: Boolean,
    useCondensedTypeface: Boolean,
    detailed: Boolean = false,
    childrenCount: Int? = null,
    wrapHeader: Boolean = false,
    scoreColor: Int? = null,
    commentHeaderInfo: CommentHeaderInfo,
  ) {
    val creatorInstance = commentView.creator.instance
    val currentTextView = headerContainer.textView1

    if (useCondensedTypeface) {
      headerContainer.setTypeface(condensedTypeface)
    } else {
      headerContainer.setTypeface(null)
    }

    val sb = SpannableStringBuilder()

    if (isCurrentUser) {
      val s = sb.length
      sb.append(context.getString(R.string.you))
      val e = sb.length
      sb.setSpan(
        RoundedBackgroundSpan(backgroundColor = infoColor, textColor = whiteTextColor),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
      sb.append(" ")
    }

    if (commentView.saved) {
      val d = Utils.tint(
        context = context,
        res = R.drawable.baseline_bookmark_24,
        color = context.getColorCompat(R.color.style_blue),
      )
      val size: Int = Utils.convertDpToPixel(16f).toInt()
      d.setBounds(0, 0, size, size)
      val s = sb.length
      sb.append("  ")
      val e = sb.length
      sb.setSpan(
        CenteredImageSpan(d),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }

    val displayFullName = when (displayInstanceStyle) {
      DisplayInstanceOptions.NeverDisplayInstance -> {
        false
      }
      DisplayInstanceOptions.OnlyDisplayNonLocalInstances -> {
        instance != creatorInstance
      }
      DisplayInstanceOptions.AlwaysDisplayInstance -> {
        true
      }
      else -> false
    }
    val creatorName = if (preferences.preferUserDisplayName) {
      commentView.creator.display_name ?: commentView.creator.name
    } else {
      commentView.creator.name
    }.trim()

    val nameStart = sb.length
    val nameEnd = nameStart + creatorName.length

    if (displayFullName) {
      sb.appendNameWithInstance(
        context = context,
        name = creatorName,
        instance = creatorInstance,
        url = LinkUtils.getLinkForPerson(creatorInstance, commentView.creator.name),
      )
    } else {
      sb.appendLink(
        text = creatorName,
        url = LinkUtils.getLinkForPerson(creatorInstance, commentView.creator.name),
        underline = false,
      )
    }

    sb.appendPronounsIfAvailable(
      context = context,
      pronouns = if (preferences.showPronounsIfAvailable) {
        commentView.creator.pronouns
      } else {
        null
      },
    )

    if (commentView.creator_is_admin == true) {
      sb.setSpan(
        ForegroundColorSpan(adminColor),
        nameStart,
        nameEnd,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
      sb.setSpan(
        StyleSpan(Typeface.BOLD),
        nameStart,
        nameEnd,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    } else if (commentView.creator_is_moderator == true) {
      sb.setSpan(
        ForegroundColorSpan(modColor),
        nameStart,
        nameEnd,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
      sb.setSpan(
        StyleSpan(Typeface.BOLD),
        nameStart,
        nameEnd,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    } else {
      sb.setSpan(
        ForegroundColorSpan(regularColor),
        nameStart,
        nameEnd,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }

    if (commentView.creator_banned_from_community) {
      sb.setSpan(
        StrikethroughSpan(),
        nameStart,
        nameEnd,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }

    var insertBigSpaceAfterName = true
    if (commentView.creator.id == commentView.post.creator_id) {
      run {
        when (preferences.opTagStyle) {
          OpTagStyleIds.TEXT_TAG_1 -> {
            sb.append(" ")
            val s = sb.length
            sb.append("OP")
            val e = sb.length
            sb.setSpan(
              RoundedBackgroundSpan(
                backgroundColor = context.getColorCompat(R.color.style_blue),
                textColor = whiteTextColor,
              ),
              s,
              e,
              Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
          }
          OpTagStyleIds.TEXT_TAG_2 -> {
            sb.append(" ")
            val s = sb.length
            sb.append("OP")
            val e = sb.length
            sb.setSpan(
              ForegroundColorSpan(context.getColorCompat(R.color.style_blue)),
              s,
              e,
              Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
            sb.setSpan(
              StyleSpan(Typeface.BOLD),
              s,
              e,
              Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
            sb.appendSeparator()
            insertBigSpaceAfterName = false
          }
          else -> {
            val d = Utils.tint(
              context = context,
              res = R.drawable.ic_op,
              color = context.getColorCompat(R.color.style_blue),
            )
            val size: Int = Utils.convertDpToPixel(14f).toInt()
            d.setBounds(0, 0, size, size)
            sb.append(" ")
            val s = sb.length
            sb.append("  ")
            val e = sb.length
            sb.setSpan(
              CenteredImageSpan(d),
              s,
              e,
              Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
          }
        }
      }
    }

    sb.appendPersonScore(commentView.creator.id, isCurrentUser)

    sb.appendNewUserWarningIfNeeded(commentHeaderInfo)
    sb.appendBotAccountTagIfNeeded(commentView.creator)

    val tag = userTagsManager.getUserTag(commentView.creator.fullName)
    if (tag != null) {
      sb.append(" ")
      val s = sb.length
      sb.append(tag.tagName)
      val e = sb.length

      sb.setSpan(
        RoundedBackgroundSpan(tag.fillColor, tag.borderColor),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }

    if (commentHeaderInfo.isAuthorCakeDay) {
      sb.appendSeparator()
      val d = Utils.tint(
        context = context,
        res = R.drawable.outline_cake_24,
        color = context.getColorCompat(R.color.style_blue),
      )
      val size: Int = Utils.convertDpToPixel(16f).toInt()
      d.setBounds(0, 0, size, size)
      val s = sb.length
      sb.append("  ")
      val e = sb.length
      sb.setSpan(
        CenteredImageSpan(d),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )

      sb.appendSeparator()

      sb.append(commentHeaderInfo.publishedTsString)
    } else {
      if (insertBigSpaceAfterName && sb.isNotEmpty()) {
        sb.append("  ")
      }
      sb.append(commentHeaderInfo.publishedTsString)
    }

    val updated = commentHeaderInfo.editedTsString
    if (showEditedDate && updated != null) {
      sb.append(" ($updated)")
    }

    if (detailed) {
      sb.appendSeparator()

      val scoreStart = sb.length
      if (score != null) {
        sb.append(
          headerContainer.context.resources.getQuantityString(
            R.plurals.point_count_format,
            score,
            LemmyUtils.abbrevScore(score.toLong()),
          ),
        )
      } else {
        sb.append(GlobalSettings.stringForUnknownScore)
      }

      if (scoreColor != null) {
        sb.setSpan(
          ForegroundColorSpan(scoreColor),
          scoreStart,
          sb.length,
          Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
      }

      if (childrenCount != null) {
        sb.appendSeparator()
        sb.append(
          headerContainer.context.resources.getQuantityString(
            R.plurals.children_count_format,
            childrenCount,
            childrenCount,
          ),
        )
      }
      headerContainer.textView1.apply {
        maxLines = 2
        isSingleLine = false
      }
    }
    if (showUpvotePercentage) {
      sb.appendSeparator()
      sb.appendUpvotePercent(commentView.upvotePercentage)
    }

    if (wrapHeader) {
      currentTextView.isSingleLine = false
      currentTextView.maxLines = 2
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        currentTextView.breakStrategy = LineBreaker.BREAK_STRATEGY_SIMPLE
      }
    } else {
      currentTextView.isSingleLine = true
    }

    if (useMultilineHeader) {
      headerContainer.multiline = true
    } else {
      headerContainer.multiline = false
    }

    currentTextView.text = sb

    currentTextView.movementMethod = makeMovementMethod(
      instance = instance,
      onPageClick = onPageClick,
      onLinkClick = onLinkClick,
      onLinkLongClick = onLinkLongClick,
    )
  }

  private fun makeMovementMethod(
    instance: String,
    onPageClick: (url: String, PageRef) -> Unit,
    onLinkClick: (url: String, text: String, linkContext: LinkContext) -> Unit,
    onLinkLongClick: (url: String, text: String) -> Unit,
  ) = CustomLinkMovementMethod().apply {
    onLinkLongClickListener = DefaultLinkLongClickListener(context, onLinkLongClick)
    onLinkClickListener = object : CustomLinkMovementMethod.OnLinkClickListener {
      override fun onClick(textView: TextView, url: String, text: String, rect: RectF): Boolean {
        val pageRef = linkResolver.parseUrl(url, instance)

        if (pageRef != null) {
          onPageClick(url, pageRef)
        } else {
          onLinkClick(url, text, LinkContext.Text)
        }
        return true
      }
    }
  }

  private fun SpannableStringBuilder.appendNewUserWarningIfNeeded(headerInfo: HeaderInfo) {
    if (!preferences.warnNewPerson) {
      return
    }

    val newUserTsString = headerInfo.newUserTsString

    if (newUserTsString != null) {
      append(" ")
      val s = length
      append(newUserTsString)
      val e = length
      setSpan(
        RoundedBackgroundSpan(
          backgroundColor = newPersonColor,
          textColor = blackTextColor,
        ),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
      append(" ")
    }
  }

  private fun SpannableStringBuilder.appendBotAccountTagIfNeeded(person: Person) {
    if (!preferences.showBotLabel) {
      return
    }

    if (!person.bot_account) {
      return
    }

    if (isNotEmpty() && get(length - 1) != ' ') {
      append(" ")
    }

    val s = length
    append("BOT")
    val e = length
    setSpan(
      RoundedBackgroundSpan(
        backgroundColor = botLabelColor,
        textColor = botLabelTextColor,
      ),
      s,
      e,
      Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
    )
    append(" ")
  }

  private fun SpannableStringBuilder.appendPersonScore(personId: Long, isCurrentUser: Boolean) {
    if (!preferences.showPerUserScores) {
      return
    }
    if (isCurrentUser) {
      return
    }

    val personScore = personTracker.getPersonScore(targetPersonId = personId)
    if (personScore != 0) {
      append(" [")
      val s = length
      append(personScore.toString())
      val e = length
      append("]")

      setSpan(
        ForegroundColorSpan(
          if (personScore > 0) {
            preferences.upvoteColor
          } else {
            preferences.downvoteColor
          },
        ),
        s,
        e,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
      )
    }
  }

  @Suppress("NOTHING_TO_INLINE")
  private inline fun SpannableStringBuilder.appendUpvotePercent(upvotePercent: Float) {
    val start = length
    append(PrettyPrintUtils.defaultShortPercentFormat.format(upvotePercent))

    if (!preferences.colorCodeUpvotePercentage || upvotePercent == 0.5f) {
      return
    }

    setSpan(
      ForegroundColorSpan(
        if (upvotePercent >= 0.5f) {
          preferences.upvoteColor
        } else {
          preferences.downvoteColor
        },
      ),
      start,
      length,
      Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
    )
  }
}

@Suppress("NOTHING_TO_INLINE")
inline fun SpannableStringBuilder.appendSeparator() {
  val s = length
  append(LemmyHeaderHelper.SEPARATOR)
  val e = length
  setSpan(
    HorizontalDividerSpan(),
    s + 1,
    e - 1,
    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
  )
}

@Suppress("NOTHING_TO_INLINE")
inline fun SpannableStringBuilder.appendSeparatorIfNeeded() {
  if (isEmpty()) return

  val s = length
  append(LemmyHeaderHelper.SEPARATOR)
  val e = length
  setSpan(
    HorizontalDividerSpan(),
    s + 1,
    e - 1,
    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
  )
}

fun TextView.setSingleLineAvoidingRelayout(isSingleLine: Boolean) {
  if (this.getTag(R.id.is_single_line) as? Boolean == isSingleLine) {
    return
  }
  this.isSingleLine = false
  this.setTag(R.id.is_single_line, isSingleLine)
}

fun TextView.setMarkdown(lemmyTextHelper: LemmyTextHelper, markdown: String) {
  text = lemmyTextHelper.getSpannable(context, markdown)
}
