package simplefsm

import chisel3._
import chisel3.simulator.scalatest.ChiselSim
import org.scalatest.flatspec.AnyFlatSpec

class ByteCounterSpec extends AnyFlatSpec with ChiselSim {
  behavior of "ByteCounter"

  it should "count, hold, clear and wrap" in {
    simulate(new ByteCounter) { dut =>
      dut.io.clear.poke(false.B)
      dut.io.inc.poke(false.B)
      dut.io.value.expect(0.U)

      dut.io.inc.poke(true.B)
      dut.clock.step(3)
      dut.io.value.expect(3.U)

      dut.io.inc.poke(false.B)
      dut.clock.step(5)
      dut.io.value.expect(3.U, "should hold when inc is low")

      dut.io.inc.poke(true.B)
      dut.io.clear.poke(true.B)
      dut.clock.step()
      dut.io.value.expect(0.U, "clear has priority over inc")

      dut.io.clear.poke(false.B)
      dut.clock.step(256)
      dut.io.value.expect(0.U, "should wrap 0xFF -> 0x00")
    }
  }
}
