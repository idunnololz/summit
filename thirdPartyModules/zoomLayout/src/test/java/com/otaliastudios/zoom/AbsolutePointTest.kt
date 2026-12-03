package com.otaliastudios.zoom

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AbsolutePointTest {

  @Test
  fun `GIVEN an absolute origin point and signed offsets WHEN adding the offsets THEN both coordinates are summed`() {
    var p = AbsolutePoint()
    assert(p.x == 0F)
    assert(p.y == 0F)

    p += AbsolutePoint(1F, 1F)

    assert(p.x == 1F)
    assert(p.y == 1F)

    p += AbsolutePoint(-1F, -1F)

    assert(p.x == 0F)
    assert(p.y == 0F)
  }

  @Test
  fun `GIVEN an absolute point and signed offsets WHEN subtracting offsets THEN both coordinates are subtracted`() {
    var p = AbsolutePoint()
    assert(p.x == 0F)
    assert(p.y == 0F)

    p -= AbsolutePoint(1F, 1F)

    assert(p.x == -1F)
    assert(p.y == -1F)

    p -= AbsolutePoint(-1F, -1F)

    assert(p.x == 0F)
    assert(p.y == 0F)
  }

  @Test
  fun `GIVEN zero and nonzero absolute points WHEN negating them THEN each coordinate changes sign`() {
    var p = AbsolutePoint()

    assert(p.x == 0F)
    assert(p.y == 0F)

    p = -p

    assert(p.x == 0F)
    assert(p.y == 0F)

    p = AbsolutePoint(1F, 1F)

    assert(p.x == 1F)
    assert(p.y == 1F)

    p = -p

    assert(p.x == -1F)
    assert(p.y == -1F)
  }

  @Test
  fun `GIVEN absolute points and scale factors WHEN multiplying them THEN both coordinates are scaled`() {
    var p = AbsolutePoint()

    assert(p.x == 0F)
    assert(p.y == 0F)

    p *= 5

    assert(p.x == 0F)
    assert(p.y == 0F)

    p = AbsolutePoint(1F, 1F)
    p = p * 3

    assert(p.x == 3F)
    assert(p.y == 3F)

    p = AbsolutePoint(2F, 2F)
    p *= 2

    assert(p.x == 4F)
    assert(p.y == 4F)
  }
}
