#   make sv     Chisel -> SystemVerilog (into generated/)
#   make sim    run the testbench, saves the waveform to build/top.vcd
#   make wave   open the waveform in GTKWave
#   make test   run the Chisel unit tests
#   make clean  delete everything that was generated

.PHONY: sv sim wave test clean

sv:
	sbt run

sim: sv
	mkdir -p build
	iverilog -g2012 -o build/tb_top.vvp tb/tb_top.sv generated/sim/*.sv
	vvp -n build/tb_top.vvp

wave:
	gtkwave build/top.vcd &

test:
	sbt test

clean:
	rm -rf build generated target project/target
