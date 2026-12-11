package simplefsm

import chisel3._
import chisel3.util._

/** Two-digit hex 7-segment decoder (combinational).
  *
  * Segment order per digit is `abcdefg` with `a` as the MSB, active-high
  * (common cathode). `segOut(13, 7)` is the high nibble, `segOut(6, 0)` the low.
  */
class Dual7Seg extends Module {
  val io = IO(new Bundle {
    val segIn  = Input(UInt(8.W))
    val segOut = Output(UInt(14.W))
  })

  io.segOut := Cat(Dual7Seg.decode(io.segIn(7, 4)), Dual7Seg.decode(io.segIn(3, 0)))
}

object Dual7Seg {
  /** Patterns for 0-F, `abcdefg`. */
  val patterns: Seq[Int] = Seq(
    0x7e, // 0  1111110
    0x30, // 1  0110000
    0x6d, // 2  1101101
    0x79, // 3  1111001
    0x33, // 4  0110011
    0x5b, // 5  1011011
    0x5f, // 6  1011111
    0x70, // 7  1110000
    0x7f, // 8  1111111
    0x7b, // 9  1111011
    0x77, // A  1110111
    0x1f, // b  0011111
    0x4e, // C  1001110
    0x3d, // d  0111101
    0x4f, // E  1001111
    0x47  // F  1000111
  )

  def decode(nibble: UInt): UInt = {
    require(nibble.getWidth == 4, "decode expects a 4-bit nibble")
    VecInit(patterns.map(_.U(7.W)))(nibble)
  }
}
