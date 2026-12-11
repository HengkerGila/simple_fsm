package simplefsm

import chisel3._
import chisel3.simulator.scalatest.ChiselSim
import org.scalatest.flatspec.AnyFlatSpec

class ButtonSpec extends AnyFlatSpec with ChiselSim {
  behavior of "Button"

  val stableCycles = 4

  /** Run `n` cycles and return how many of them had `pulse` high. */
  def countPulses(dut: Button, n: Int): Int =
    (0 until n).count { _ =>
      val p = dut.io.pulse.peek().litToBoolean
      dut.clock.step()
      p
    }

  it should "ignore glitches shorter than stableCycles" in {
    simulate(new Button(stableCycles)) { dut =>
      dut.io.raw.poke(false.B)
      dut.clock.step(10)
      for (_ <- 0 until 5) {
        dut.io.raw.poke(true.B)
        dut.clock.step(stableCycles - 1)
        dut.io.raw.poke(false.B)
        dut.clock.step(1)
      }
      dut.io.raw.poke(false.B)
      assert(countPulses(dut, 20) == 0)
      dut.io.level.expect(false.B)
    }
  }

  it should "emit exactly one pulse per held press" in {
    simulate(new Button(stableCycles)) { dut =>
      dut.io.raw.poke(false.B)
      dut.clock.step(10)
      dut.io.raw.poke(true.B)
      assert(countPulses(dut, 50) == 1)
      dut.io.level.expect(true.B)
      dut.io.raw.poke(false.B)
      assert(countPulses(dut, 20) == 0, "release must not pulse")
      dut.io.level.expect(false.B)
    }
  }
}
