package com.woniuxy.lambda;

import java.util.function.Consumer;

public class Test {
    public static void main(String[] args) {

        Interview f1 = (int a, int b) -> {
            return a + b;
        };
        System.out.println(f1.add(2, 3));


        Interview f2 = (a, b) -> {
            return a + b;
        };
        System.out.println(f2.add(2, 3));


        Interview f3 = (a, b) -> a + b;
        System.out.println(f3.add(2, 3));
    }

    public static void log(Consumer<String> consumer, String one){
        // 这里其实是没有实现方法的哦，只是写死2个入参
        consumer.accept(one);
    }


}
