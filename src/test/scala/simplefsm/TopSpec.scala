package simplefsm

import chisel3._
import chisel3.simulator.scalatest.ChiselSim
import org.scalatest.flatspec.AnyFlatSpec

class TopSpec extends AnyFlatSpec with ChiselSim {
  behavior of "Top"

  val debounce = 4

  def segFor(v: Int): BigInt =
    BigInt((Dual7Seg.patterns(v >> 4) << 7) | Dual7Seg.patterns(v & 0xf))

  def press(dut: Top, hold: Int = 20, gap: Int = 20): Unit = {
    dut.io.incBtn.poke(true.B)
    dut.clock.step(hold)
    dut.io.incBtn.poke(false.B)
    dut.clock.step(gap)
  }

  it should "count button presses and show them in hex" in {
    simulate(new Top(debounce)) { dut =>
      dut.io.incBtn.poke(false.B)
      dut.io.clearBtn.poke(false.B)
      dut.clock.step(10)
      dut.io.seg.expect(segFor(0x00).U)

      for (_ <- 0 until 0x1b) press(dut)
      dut.io.seg.expect(segFor(0x1b).U, "27 presses should show 1b")

      // holding the button a long time is still one press
      press(dut, hold = 200)
      dut.io.seg.expect(segFor(0x1c).U)
    }
  }

  it should "clear while the clear button is held" in {
    simulate(new Top(debounce)) { dut =>
      dut.io.incBtn.poke(false.B)
      dut.io.clearBtn.poke(false.B)
      dut.clock.step(10)
      for (_ <- 0 until 5) press(dut)
      dut.io.seg.expect(segFor(0x05).U)

      dut.io.clearBtn.poke(true.B)
      dut.clock.step(20)
      dut.io.seg.expect(segFor(0x00).U)
      press(dut)
      dut.io.seg.expect(segFor(0x00).U, "inc is ignored while clear is held")

      dut.io.clearBtn.poke(false.B)
      dut.clock.step(20)
      press(dut)
      dut.io.seg.expect(segFor(0x01).U)
    }
  }
}
