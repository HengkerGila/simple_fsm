import chisel3._

class NextState extends Module {
    val io = IO(new Bundle {
        val nsIn = Input(Uint(8.W))
        val nsOut = Output(Uint(8.W))
    })

    
}