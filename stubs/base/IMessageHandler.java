package cpw.mods.fml.common.network.simpleimpl; public interface IMessageHandler<T extends IMessage,V extends IMessage> {V onMessage(T request,MessageContext context);}
