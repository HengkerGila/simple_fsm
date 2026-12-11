package simplefsm

import chisel3._
import chisel3.util._

/** Conditions a raw push-button input.
  *
  *   - 2-flop synchronizer (the button is asynchronous to the clock)
  *   - debouncer: `level` only changes after the input has held a new value
  *     for `stableCycles` consecutive cycles
  *   - rising-edge detector: `pulse` is high for exactly one cycle per press
  *
  * Pick `stableCycles` for roughly 10-20 ms at your board clock,
  * e.g. 1_000_000 at 50 MHz = 20 ms.
  */
class Button(stableCycles: Int) extends Module {
  require(stableCycles >= 1, "stableCycles must be >= 1")

  val io = IO(new Bundle {
    val raw   = Input(Bool())
    val level = Output(Bool())
    val pulse = Output(Bool())
  })

  val synced = RegNext(RegNext(io.raw, false.B), false.B)

  val stable = RegInit(false.B)
  val count  = RegInit(0.U(log2Ceil(stableCycles + 1).W))

  when(synced === stable) {
    count := 0.U
  }.elsewhen(count === (stableCycles - 1).U) {
    stable := synced
    count  := 0.U
  }.otherwise {
    count := count + 1.U
  }

  io.level := stable
  io.pulse := stable && !RegNext(stable, false.B)
}
