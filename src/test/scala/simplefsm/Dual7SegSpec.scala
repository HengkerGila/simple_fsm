package simplefsm

import chisel3._
import chisel3.simulator.scalatest.ChiselSim
import org.scalatest.flatspec.AnyFlatSpec

class Dual7SegSpec extends AnyFlatSpec with ChiselSim {
  behavior of "Dual7Seg"

  it should "decode every byte to two hex digits" in {
    simulate(new Dual7Seg) { dut =>
      for (v <- 0 until 256) {
        dut.io.segIn.poke(v.U)
        val expected = (Dual7Seg.patterns(v >> 4) << 7) | Dual7Seg.patterns(v & 0xf)
        dut.io.segOut.expect(expected.U, f"value 0x$v%02X")
      }
    }
  }

  it should "use the standard abcdefg patterns" in {
    simulate(new Dual7Seg) { dut =>
      dut.io.segIn.poke("h0A".U)
      dut.io.segOut.expect("b1111110_1110111".U) // "0A"
      dut.io.segIn.poke("h8F".U)
      dut.io.segOut.expect("b1111111_1000111".U) // "8F"
    }
  }
}
