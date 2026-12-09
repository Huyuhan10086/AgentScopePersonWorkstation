package com.woniuxy;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class SocketServer {
    public static void main(String[] args)throws IOException {
        ServerSocket serverSocket=new ServerSocket(6379);
        System.out.println("服务端正在启动");
        Socket cilent=serverSocket.accept();
        System.out.println("客户端的消息"+cilent);
        InputStream inputStream=cilent.getInputStream();
        OutputStream outputStream=cilent.getOutputStream();
        while(true){
            byte[] content=new byte[1024];
            inputStream.read(content);
            System.out.println("客户端发来的消息"+new String(content).trim());
            Scanner scanner=new Scanner(System.in);
            System.out.println("服务端说：");
            
        }


    }
}
