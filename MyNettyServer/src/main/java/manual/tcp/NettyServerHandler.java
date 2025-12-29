package manual.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class NettyServerHandler extends SimpleChannelInboundHandler<String> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) throws Exception {
        System.out.println("read...");

        // 기존 로직: 앞 4자리를 헤더(길이)로 인식
        if (msg.length() < 4)
            return;

        String header = msg.substring(0, 4);
        int bodyLength = Integer.parseInt(header);
        String body = msg.substring(4, 4 + bodyLength);

        System.out.println("recv length: " + header);
        System.out.println("recv data: " + body);

        System.out.println("write...");
        String retMessage = "00261000KIMCHEOLSU20160720SP01";
        System.out.println("send message: " + retMessage);

        // 데이터 전송 및 연결 종료 (기존 코드의 br.close()와 유사한 동작)
        ctx.writeAndFlush(retMessage);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        cause.printStackTrace();
        ctx.close();
    }
}