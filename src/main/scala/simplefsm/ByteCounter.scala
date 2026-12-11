package simplefsm

import chisel3._

/** 8-bit up-counter.
  *
  * `clear` has priority over `inc`. Wraps from 0xFF back to 0x00.
  */
class ByteCounter extends Module {
  val io = IO(new Bundle {
    val inc   = Input(Bool())
    val clear = Input(Bool())
    val value = Output(UInt(8.W))
  })

  val count = RegInit(0.U(8.W))

  when(io.clear) {
    count := 0.U
  }.elsewhen(io.inc) {
    count := count + 1.U
  }

  io.value := count
}
