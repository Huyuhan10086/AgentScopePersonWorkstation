package com.woniuxy.Stream;

import com.woniuxy.entity.UserPO;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static cn.hutool.poi.excel.sax.AttributeName.t;

public class FirstTest {
    public static void main(String[] args) {
        List<UserPO> users = IntStream.range(1, 1000)  //遍历流式执行 123……1000
                .mapToObj((int value) -> { //实参是？？上游的range这个返回的数据 value = 1~999
                    return UserPO.builder()
                            .id((long) value)
                            .username(value % 2 == 0 ? "root" + value % 100 : "admin" + value % 100)
                            .age(value % 100)
                            .email(value % 2 == 0 ? "男" : "女") //当性别用
                            .build();
                })  //map是转换成对象
                .toList();


        List<UserPO> list = users.stream()
                .filter(t -> t.getAge() >= 18 && t.getAge() <= 65)
                .toList();
        list.forEach(System.out::println);

        List<UserPO> list2 = users.stream()
                .map(t -> {
                    t.setEmail(t.getId() % 2 == 0 ? "男" : "女");
                    return t;
                })
                .filter(t -> "男".equals(t.getEmail()))
                .toList();
        list.forEach(System.out::println);

        List<UserPO> list3 = users.stream()
                .filter(t -> t != null
                        && t.getUsername() != null
                        && t.getUsername().contains("admin"))
                .toList();
        list.forEach(System.out::println);

        List<UserPO> list4 = users.stream()
                .filter(t -> t.getAge() > 0)
                .sorted((o1, o2) -> {
                    if (o1.getAge() > o2.getAge()) {
                        return 1;
                    }
                    if (o1.getAge() < o2.getAge()) {
                        return -1;
                    }

                    if (o1.getId() > o2.getId()) {
                        return 1;
                    }
                    if (o1.getId() < o2.getId()) {
                        return -1;
                    }

                    return 0;
                })
                .toList();
                list.forEach(System.out::println);

        Map<String, Long> list5 = users.stream()
                .collect(Collectors.groupingBy(user -> user.getEmail(),
                        Collectors.counting()
                ));
















    }
}
