package manual.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class NettyClientHandler extends SimpleChannelInboundHandler<String> {
    private final String message;
    private long startTime; // 시작 시간 기록용

    public NettyClientHandler(String message) {
        this.message = message;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        // 1. 연결 성공 로그 (Connected to...)
        startTime = System.currentTimeMillis();
        System.out.println("TCPSimpleClient:Connected to " + ctx.channel().remoteAddress());

        // 2. 메시지 전송 및 로그 (Send message...)
        System.out.println("TCPSimpleClient:Send message : " + message);
        ctx.writeAndFlush(message);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        // 3. 헤더 길이 및 바디 데이터 로그 (기존 로직 이식)
        // Netty는 프레임워크 특성상 msg에 이미 완성된 데이터가 들어오므로 substring으로 파싱합니다.
        if (msg.length() >= 4) {
            String header = msg.substring(0, 4);
            System.out.println("recv length: " + header);

            try {
                int bodyLength = Integer.parseInt(header);
                // 실제 수신된 데이터가 헤더 길이만큼 있는지 확인 후 출력
                if (msg.length() >= 4 + bodyLength) {
                    String body = msg.substring(4, 4 + bodyLength);
                    System.out.println("TCPSimpleClient:recv data: " + body);
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Header is not a number");
            }
        }

        // 4. 소요 시간 계산 및 출력 (TIME : ...ms)
        long endTime = System.currentTimeMillis();
        System.out.println("TCPSimpleClient:TIME : " + (endTime - startTime) + "(ms)");

        // 5. 작업 완료 후 연결 종료 (close)
        ctx.close();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        cause.printStackTrace();
        ctx.close();
    }
}