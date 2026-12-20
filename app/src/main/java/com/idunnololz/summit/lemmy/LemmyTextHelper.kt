package com.idunnololz.summit.lemmy

import android.content.Context
import android.graphics.RectF
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.URLSpan
import android.text.util.Linkify
import android.util.Log
import android.widget.TextView
import androidx.core.text.getSpans
import coil3.imageLoader
import coil3.request.Disposable
import coil3.request.ImageRequest
import coil3.request.allowHardware
import com.idunnololz.summit.R
import com.idunnololz.summit.lemmy.post.QueryMatchHelper.HighlightTextData
import com.idunnololz.summit.links.LinkContext
import com.idunnololz.summit.links.LinkResolver
import com.idunnololz.summit.preferences.Preferences
import com.idunnololz.summit.util.ContentUtils.isUrlImage
import com.idunnololz.summit.util.ContentUtils.isUrlVideo
import com.idunnololz.summit.util.CustomLinkMovementMethod
import com.idunnololz.summit.util.DefaultLinkLongClickListener
import com.idunnololz.summit.util.ImagesAsLinksPlugin
import com.idunnololz.summit.util.coil.CoilImagesPlugin
import com.idunnololz.summit.util.coil.CoilImagesPlugin.CoilStore
import com.idunnololz.summit.util.ext.getColorCompat
import com.idunnololz.summit.util.ext.getColorFromAttribute
import com.idunnololz.summit.util.markwon.InlineHtmlFixerPlugin
import com.idunnololz.summit.util.markwon.LemmyMentionsPlugin
import com.idunnololz.summit.util.markwon.MatchedTextSpan
import com.idunnololz.summit.util.markwon.SpoilerPlugin
import com.idunnololz.summit.util.markwon.SubScriptSpan
import com.idunnololz.summit.util.markwon.SuperScriptSpan
import com.idunnololz.summit.util.markwon.updateHighlightTextData
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.Markwon
import io.noties.markwon.core.MarkwonTheme
import io.noties.markwon.ext.strikethrough.StrikethroughPlugin
import io.noties.markwon.ext.tables.TablePlugin
import io.noties.markwon.html.HtmlPlugin
import io.noties.markwon.image.AsyncDrawable
import io.noties.markwon.linkify.LinkifyPlugin
import io.noties.markwon.simple.ext.SimpleExtPlugin
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LemmyTextHelper @Inject constructor(
  private val preferences: Preferences,
  private val linkResolver: LinkResolver,
) {

  companion object {
    private const val TAG = "LemmyTextHelper"
  }

  private var markwon: Markwon? = null
  private var markwonWithHtml: Markwon? = null
  private var noMediaMarkwon: Markwon? = null

  private val autoLinkPhoneNumbers: Boolean
    get() = preferences.autoLinkPhoneNumbers
  private val autoLinkIpAddresses: Boolean
    get() = preferences.autoLinkIpAddresses

  private val ipPattern = Pattern.compile(
    "((25[0-5]|2[0-4][0-9]|[0-1][0-9]{2}|[1-9][0-9]|[1-9])\\.(25[0-5]|2[0-4]" +
      "[0-9]|[0-1][0-9]{2}|[1-9][0-9]|[1-9]|0)\\.(25[0-5]|2[0-4][0-9]|[0-1]" +
      "[0-9]{2}|[1-9][0-9]|[1-9]|0)\\.(25[0-5]|2[0-4][0-9]|[0-1][0-9]{2}" +
      "|[1-9][0-9]|[0-9]))",
  )

  fun bindText(
    textView: TextView,
    text: String,
    instance: String,
    spannedText: Spanned? = null,
    highlight: HighlightTextData? = null,
    showMediaAsLinks: Boolean = false,
    supportHtml: Boolean = false,
    onImageClick: (url: String, peek: Boolean) -> Unit,
    onVideoClick: (url: String) -> Unit,
    onPageClick: (url: String, PageRef) -> Unit,
    onLinkClick: (url: String, text: String, linkContext: LinkContext) -> Unit,
    onLinkLongClick: (url: String, text: String) -> Unit,
  ): Spanned? {
    val spannable = bindLemmyText(
      textView = textView,
      text = text,
      spannableText = spannedText,
      highlight = highlight,
      showMediaAsLinks = showMediaAsLinks,
      supportHtml = supportHtml
    )

    textView.movementMethod = CustomLinkMovementMethod().apply {
      onLinkClickListener = object : CustomLinkMovementMethod.OnLinkClickListener {
        override fun onClick(textView: TextView, url: String, text: String, rect: RectF): Boolean {
          val pageRef = linkResolver.parseUrl(url, instance)

          if (isUrlVideo(url)) {
            onVideoClick(url)
          } else if (isUrlImage(url)) {
            onImageClick(url, false)
          } else if (pageRef != null) {
            onPageClick(url, pageRef)
          } else {
            onLinkClick(url, text, LinkContext.Text)
          }
          return true
        }
      }
      onLinkLongClickListener = DefaultLinkLongClickListener(textView.context, { url, text ->
        if (preferences.peekImagesOnLongPress && isUrlImage(url)) {
          onImageClick(url, true)
        } else {
          onLinkLongClick(url, text)
        }
      })
      this.onImageClickListener = { url ->
        if (isUrlVideo(url)) {
          onVideoClick(url)
        } else {
          onImageClick(url, false)
        }
      }
    }

    return spannable
  }

  fun bindSimpleText(textView: TextView, text: String) {
    val markwon = getMarkwon(textView.context)
    markwon.setMarkdown(textView, text)
    textView.movementMethod = null
  }

  fun getSpannable(context: Context, text: String): Spanned = try {
    val markwon = getMarkwon(context)

    markwon.toMarkdown(text)
  } catch (e: Exception) {
    // java.lang.IndexOutOfBoundsException: setSpan (2445 ... 2449) ends beyond length 2448

    Log.e(TAG, "Error parsing text", e)

    SpannableStringBuilder(text)
  }

  private fun bindLemmyText(
    textView: TextView,
    text: String,
    spannableText: Spanned? = null,
    highlight: HighlightTextData?,
    showMediaAsLinks: Boolean,
    supportHtml: Boolean,
  ): Spanned? {
    val context = textView.context
    val markwon = if (showMediaAsLinks) {
      getNoMediaMarkwon(context)
    } else if (supportHtml) {
      getMarkwonWithHtml(context)
    } else {
      getMarkwon(context)
    }

    return try {
      val parsedText = spannableText ?: markwon.toMarkdown(text)
      val spanned = SpannableStringBuilder(parsedText)

      if (!autoLinkIpAddresses) {
        val spans = spanned.getSpans<URLSpan>(0, spanned.length)
        for (s in spans) {
          val linkText = spanned.subSequence(
            spanned.getSpanStart(s),
            spanned.getSpanEnd(s),
          )

          val matcher = ipPattern.matcher(linkText)
          if (matcher.find() &&
            matcher.group().length == linkText.length &&
            "http://$linkText" == s.url
          ) {
            spanned.removeSpan(s)
          }
        }
      }

      if (highlight != null) {
        val highlightColor = context.getColorFromAttribute(
          com.google.android.material.R.attr.colorSurfaceInverse,
        )
        val highlightTextColor = context.getColorFromAttribute(
          com.google.android.material.R.attr.colorOnSurfaceInverse,
        )
        val currentQueryColor = context.getColorFromAttribute(
          androidx.appcompat.R.attr.colorPrimary,
        )
        val queryHighlight = highlight.query
        val queryLength = queryHighlight.length
        var curStartIndex = 0
        var matchIndex = 0

        while (true) {
          val index = spanned.indexOf(queryHighlight, curStartIndex, ignoreCase = true)

          if (index < 0) {
            break
          }

          val matchedTextSpan = MatchedTextSpan(
            matchIndex = matchIndex,
            backgroundColor = highlightColor,
            foregroundColor = highlightTextColor,
            highlightColor = currentQueryColor,
            highlight = highlight.matchIndex == matchIndex,
          )
          spanned.setSpan(
            matchedTextSpan,
            index,
            index + queryLength,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
          )
          curStartIndex = index + queryLength

          matchIndex++
        }
      }

      markwon.setParsedMarkdown(textView, spanned)

      textView.setTag(R.id.highlight_text_data, highlight)

      updateHighlightTextData(textView)

      parsedText
    } catch (e: Exception) {
      Log.w(TAG, "Error parsing markdown. Falling back to plain text", e)
      textView.text = text

      null
    }
  }

  private class LemmyPlugin(
    private val context: Context,
  ) : AbstractMarkwonPlugin() {

    companion object {
      private const val STYLE_BLOCK = 1
      private const val STYLE_INLINE = 2
    }

    /**
     * 1. Matches against spoiler (ending) tags
     */
    private val largeRegex = Pattern.compile(
      """([^\n])(\n:::(?:\n|${'$'}))""",
    )

    private fun processAll(s: String): String {
      val s = fixTicks(s)
      val matcher = largeRegex.matcher(s)
      val sb = StringBuffer()
      while (matcher.find()) {
        val replaced = matcher.group(1)
        val spoilerEndTag = matcher.group(2)
        if (spoilerEndTag != null) {
          matcher.appendReplacement(
            sb,
            "$replaced\n$spoilerEndTag",
          )
          continue
        }
      }
      matcher.appendTail(sb)
      return sb.toString()
    }

    private fun fixTicks(s: String): String {
      if (!s.contains('`')) {
        return s
      }

      fun hasUninterruptedBacktick(startIndex: Int): Boolean {
        var index = startIndex
        while (true) {
          if (index >= s.length) {
            return false
          }
          val c = s[index]

          if (c == '>') return false
          if (c == '\n' && s.getOrNull(index + 1) == '\n') return false
          if (c == '-' &&
            s.getOrNull(index + 1) == '-' &&
            s.getOrNull(index + 2) == '-'
          ) {
            return false
          }
          if (c == '-' && s.getOrNull(index + 1) == ' ') return false
          if (c == '`') return true

          index++
        }
      }

      val sb = StringBuilder()
      var currentBlockType: Int = 0
      var index = 0
      while (true) {
        if (index == s.length) {
          break
        }

        val c = s[index]
        if (c == '`') {
          if (s.getOrNull(index + 1) == '`' && s.getOrNull(index + 2) == '`') {
            if (currentBlockType == STYLE_BLOCK) {
              currentBlockType = 0
            } else {
              currentBlockType = STYLE_BLOCK
            }
            index += 2
            sb.append("```")
          } else {
            if (currentBlockType == STYLE_INLINE) {
              currentBlockType = 0
            } else if (hasUninterruptedBacktick(index + 1)) {
              currentBlockType = STYLE_INLINE
            }
            sb.append("`")
          }
        } else {
          if (currentBlockType == STYLE_INLINE) {
            if (c == '\n') {
              sb.append(" ")
            } else {
              sb.append(c)
            }
          } else {
            sb.append(c)
          }
        }

        index++
      }

      return sb.toString()
    }

    override fun processMarkdown(markdown: String): String = processAll(markdown)

    override fun configureTheme(builder: MarkwonTheme.Builder) {
      builder.blockQuoteColor(context.getColorCompat(R.color.colorQuoteLine))
        .thematicBreakColor(context.getColorCompat(R.color.colorQuoteLine))
        .headingBreakHeight(0)
    }
  }

  fun resetMarkwon(context: Context) {
    markwon = createMarkwon(context = context, inlineMedia = true, supportHtml = false)
    markwonWithHtml = null
    noMediaMarkwon = null
  }

  private fun getMarkwon(context: Context) =
    markwon ?: createMarkwon(
      context = context.applicationContext,
      inlineMedia = true,
      supportHtml = false
    ).also {
      markwon = it
    }

  private fun getMarkwonWithHtml(context: Context) =
    markwonWithHtml ?: createMarkwon(
      context = context.applicationContext,
      inlineMedia = true,
      supportHtml = true,
    ).also {
      markwon = it
    }

  private fun getNoMediaMarkwon(context: Context) =
    noMediaMarkwon ?: createMarkwon(
      context = context.applicationContext,
      inlineMedia = false,
      supportHtml = false
    ).also {
      noMediaMarkwon = it
    }

  private fun createMarkwon(
    context: Context,
    inlineMedia: Boolean,
    supportHtml: Boolean,
  ): Markwon =
    Markwon.builder(context)
      .apply {
        if (inlineMedia) {
          usePlugin(
            CoilImagesPlugin(
              context = context,
              preferences = preferences,
              coilStore = object : CoilStore {
                override fun load(drawable: AsyncDrawable): ImageRequest =
                  ImageRequest.Builder(context)
                    // Needed for the "take screenshot" feature
                    .allowHardware(false)
                    .data(drawable.destination)
                    .build()

                override fun cancel(disposable: Disposable) {
                  disposable.dispose()
                }
              },
              imageLoader = context.applicationContext.imageLoader,
            ),
          )
        } else {
          usePlugin(ImagesAsLinksPlugin())
        }
        if (supportHtml) {
          usePlugin(HtmlPlugin.create())
        }
      }
      .usePlugin(
        LinkifyPlugin.create(
          if (autoLinkPhoneNumbers) {
            Linkify.EMAIL_ADDRESSES or Linkify.PHONE_NUMBERS or Linkify.WEB_URLS
          } else {
            Linkify.EMAIL_ADDRESSES or Linkify.WEB_URLS
          },
          true,
        ),
      )
      .usePlugin(TablePlugin.create(context))
      .usePlugin(LemmyPlugin(context))
      .usePlugin(StrikethroughPlugin.create())
      .usePlugin(SpoilerPlugin())
      .usePlugin(LemmyMentionsPlugin())
      .usePlugin(InlineHtmlFixerPlugin)
      .usePlugin(
        SimpleExtPlugin.create().apply {
          addExtension(1, '^') { _, _ ->
            SuperScriptSpan()
          }
        },
      )
      .usePlugin(
        SimpleExtPlugin.create().apply {
          addExtension(1, '~') { _, _ ->
            SubScriptSpan()
          }
        },
      )
      .build()
}
