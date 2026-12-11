# simple_fsm

A simple State Machine written in chisel.

It has two 7-Segment decoder that would count up.


## Files

```
src/main/scala/simplefsm/   the hardware (Chisel)
src/test/scala/simplefsm/   unit tests, one per block
tb/tb_top.sv                testbench that makes the waveform
Makefile                    shortcuts for everything below
```


## Requirements

- A Java JDK and [sbt](https://www.scala-sbt.org/)
- [Icarus Verilog](https://steveicarus.github.io/iverilog/) (`iverilog`) to run the testbench
- [GTKWave](https://gtkwave.sourceforge.net/) to look at the waveform



## Test

**1. Unit tests** 

```
make test
```

**2. Simulation + waveform**

```
make sim
```

**3. Look at the waveform:**

```
make wave
```



## Clean up

```
make clean
```
