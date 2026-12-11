package simplefsm

import chisel3._
import circt.stage.ChiselStage

/** Press `incBtn` to count up by one, hold `clearBtn` to reset the count to 0.
  * The count is shown as two hex digits on `seg` (see [[Dual7Seg]] for bit order).
  *
  * @param debounceCycles cycles a button must be stable before it registers
  */
class Top(debounceCycles: Int = 1000000) extends Module {
  val io = IO(new Bundle {
    val incBtn   = Input(Bool())
    val clearBtn = Input(Bool())
    val seg      = Output(UInt(14.W))
  })

  val incButton   = Module(new Button(debounceCycles))
  val clearButton = Module(new Button(debounceCycles))
  val counter     = Module(new ByteCounter)
  val display     = Module(new Dual7Seg)

  incButton.io.raw   := io.incBtn
  clearButton.io.raw := io.clearBtn

  counter.io.inc   := incButton.io.pulse
  counter.io.clear := clearButton.io.level

  display.io.segIn := counter.io.value
  io.seg           := display.io.segOut
}

/** `sbt run` writes two copies of the SystemVerilog:
  *   - generated/synth: real debounce time (20 ms at 50 MHz), for the FPGA
  *   - generated/sim:   debounce of 4 cycles, so the testbench in tb/ runs fast
  */
object Main extends App {
  // Plain Verilog output, so Icarus Verilog (and older FPGA tools) can read it.
  val firtoolOpts = Array(
    "-disable-all-randomization",
    "-strip-debug-info",
    "--lowering-options=disallowLocalVariables,disallowPackedArrays,noAlwaysComb"
  )

  ChiselStage.emitSystemVerilogFile(new Top, Array("--target-dir", "generated/synth"), firtoolOpts)
  ChiselStage.emitSystemVerilogFile(new Top(debounceCycles = 4), Array("--target-dir", "generated/sim"), firtoolOpts)
}
