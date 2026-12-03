package com.idunnololz.summit.models.processed

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TagParserTest {

  @Test
  fun `GIVEN an empty title WHEN parsing tags THEN the title stays empty and no tags are returned`() {
    val title = ""
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo(title)
    assertThat(result.tags).isEmpty()
  }

  @Test
  fun `GIVEN a title without tags WHEN parsing tags THEN the title is preserved and no tags are returned`() {
    val title = "asdf"
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo(title)
    assertThat(result.tags).isEmpty()
  }

  @Test
  fun `GIVEN an unmatched opening bracket WHEN parsing tags THEN the title is preserved and no tags are returned`() {
    val title = "[asdf"
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo(title)
    assertThat(result.tags).isEmpty()
  }

  @Test
  fun `GIVEN a stray closing bracket mid title WHEN parsing tags THEN the title stays intact and tags are empty`() {
    val title = "dfs]df"
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo(title)
    assertThat(result.tags).isEmpty()
  }

  @Test
  fun `GIVEN an unmatched trailing bracket WHEN parsing tags THEN the title is preserved and no tags are returned`() {
    val title = "dfsdf]"
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo(title)
    assertThat(result.tags).isEmpty()
  }

  @Test
  fun `GIVEN unpaired brackets in a title WHEN parsing tags THEN the title is preserved and no tags are returned`() {
    val title = "d]fsd]f]asd[ad"
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo(title)
    assertThat(result.tags).isEmpty()
  }

  @Test
  fun `GIVEN tags at both ends of a title WHEN parsing tags THEN both tags and the trimmed title are returned`() {
    val title = "[aa] dfs [df]"
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo("dfs")
    assertThat(result.tags).containsExactly(PostTag.CustomTag("aa"), PostTag.CustomTag("df"))
  }

  @Test
  fun `GIVEN a title containing only a tag WHEN parsing tags THEN the tag and an empty title are returned`() {
    val title = "[abc]"
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo("")
    assertThat(result.tags).containsExactly(PostTag.CustomTag("abc"))
  }

  @Test
  fun `GIVEN a tag followed by an unmatched opening bracket WHEN parsing tags THEN the bracket remains in the title`() {
    val title = "[abc]["
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo("[")
    assertThat(result.tags).containsExactly(PostTag.CustomTag("abc"))
  }

  @Test
  fun `GIVEN an unmatched closing bracket followed by a tag WHEN parsing tags THEN the bracket remains in the title`() {
    val title = "][abc]"
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo("]")
    assertThat(result.tags).containsExactly(PostTag.CustomTag("abc"))
  }

  @Test
  fun `GIVEN empty bracket pairs in a title WHEN parsing tags THEN the title stays intact and tags are empty`() {
    val title = "[]test[]test[]"
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo(title)
    assertThat(result.tags).isEmpty()
  }

  @Test
  fun `GIVEN empty brackets at both ends WHEN parsing tags THEN the title and inner bracketed text are preserved`() {
    val title = "[][asdf]test[]test[asdf][]"
    val result = TagParser.parseTags(title)

    assertThat(result.title).isEqualTo(title)
    assertThat(result.tags).isEmpty()
  }
}
