`timescale 1ns/1ps

// Testbench for generated/sim/Top.sv
// Presses the buttons, checks the count, and saves the waveform to build/top.vcd
module tb_top;
  logic        clock    = 0;
  logic        reset    = 1;
  logic        incBtn   = 0;
  logic        clearBtn = 0;
  wire  [7:0]  segIn;   // the count, going into the 7-segment decoder
  wire  [13:0] segOut;  // the 7-segment pins: [13:7] = left digit, [6:0] = right digit

  Top dut (
    .clock      (clock),
    .reset      (reset),
    .io_incBtn  (incBtn),
    .io_clearBtn(clearBtn),
    .io_seg     (segOut)
  );
  assign segIn = dut.display.io_segIn;

  always #10 clock = ~clock;  // 50 MHz

  int errors = 0;

  // Wait n clock cycles. Inputs change on the falling edge so they're stable at the rising edge.
  task wait_cycles(input int n);
    repeat (n) @(negedge clock);
  endtask

  // Hold the inc button for `hold` cycles, then release it.
  task press(input int hold);
    incBtn = 1; wait_cycles(hold);
    incBtn = 0; wait_cycles(20);
  endtask

  task check(input [7:0] expected);
    if (segIn !== expected) begin
      $display("FAIL at %0t ns: count is %h, expected %h", $time, segIn, expected);
      errors++;
    end else
      $display("ok   count = %h", segIn);
  endtask

  initial begin
    $dumpfile("build/top.vcd");
    $dumpvars(0, clock, reset, incBtn, clearBtn, segIn, segOut);

    wait_cycles(3);
    reset = 0;
    wait_cycles(5);
    check(8'h00);

    repeat (3) press(20);   // 3 normal presses
    check(8'h03);

    press(2);               // too short: ignored by the debouncer
    check(8'h03);

    press(200);             // long hold: still counts once
    check(8'h04);

    repeat (12) press(20);  // 4 + 12 = 16 = 0x10
    check(8'h10);

    clearBtn = 1;           // hold clear
    wait_cycles(20);
    check(8'h00);
    clearBtn = 0;
    wait_cycles(20);

    press(20);
    check(8'h01);

    if (errors != 0) $fatal(1, "FAIL: %0d check(s) failed", errors);
    $display("PASS");
    $finish;
  end
endmodule
