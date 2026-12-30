package cpw.mods.fml.common.network.simpleimpl; public interface IMessage {void fromBytes(io.netty.buffer.ByteBuf b); void toBytes(io.netty.buffer.ByteBuf b);}
