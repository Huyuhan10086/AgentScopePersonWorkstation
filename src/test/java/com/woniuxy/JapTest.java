package com.woniuxy;

import com.woniuxy.entity.UserPO;
import com.woniuxy.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;


@SpringBootTest
public class JapTest {
    @Autowired
    UserMapper userMapper;
    @Test
    public void create(){
        for (int i = 0; i < 100; i++) {
            UserPO userPO = new UserPO();
            userPO.setUsername("admin"+i);
            userPO.setPassword("123456");
            userPO.setEmail((Integer.parseInt("1162241253")+i)+"@qq.com");
            //insert into userinfo (age,email,nickname,password,status,username) values (?,?,?,?,?,?)
            userMapper.save(userPO);
        }
    }

    @Test
    public void update(){
        UserPO userPO = new UserPO();
        userPO.setId(1L);
        userPO.setUsername("root");
        userPO.setPassword("123456");
        userPO.setEmail("3834@qq.com");
        //select up1_0.id,up1_0.age,up1_0.email,up1_0.nickname,up1_0.password,up1_0.status,up1_0.username from userinfo up1_0 where up1_0.id=?
        //update userinfo set age=?,email=?,nickname=?,password=?,status=?,username=? where id=?
        //第一条先判断id是否存在数据，第二条，才更新数据
        userMapper.save(userPO);
    }

    @Test
    public void findOne(){
        // select up1_0.id,up1_0.age,up1_0.email,up1_0.nickname,up1_0.password,up1_0.status,up1_0.username from userinfo up1_0 where up1_0.id=?
        Optional<UserPO> userOpt = userMapper.findById(1L);
        //可以快速判空
        userOpt.ifPresent(System.out::println);
    }
    @Test
    public void remove(){
        // select up1_0.id,up1_0.age,up1_0.email,up1_0.nickname,up1_0.password,up1_0.status,up1_0.username from userinfo up1_0 where up1_0.id=?
        // delete from userinfo where id=?
        // 底层先查，再删。
        userMapper.deleteById(3L);
    }

    @Test
    public void findAnything(){
        //任意需求查询，不通过id，where username="root" and password = "123456";
        //select up1_0.id,up1_0.age,up1_0.email,up1_0.nickname,up1_0.password,up1_0.status,up1_0.username
        // from userinfo up1_0
        // where up1_0.username=? and up1_0.password=?
        UserPO userPO = userMapper.findOneByUsernameAndPassword("root","123456");
        System.out.println(userPO);
    }
    //使用用户名或者邮箱 来查询是否有这个账号？
    //分页：动态sql
    @Test
    public void findAll(){
        //1.排序方案1：findAll(Sort方法，排序);
//        List<UserPO> all = userMapper.findAll(Sort.by(Sort.Direction.DESC, "username"));
//        System.out.println(all);
        //2. 排序方案2： order by username desc;  倒序查询
//        List<UserPO> al1 = userMapper.findAllByOrderByUsernameDesc();
//        System.out.println(al1);

        //3.分页查询:pageNumber 是从0开始的，JPA里面。 Mybatis-plus是从 1开始分页。明显的区别
        // 拿到的是page分页对象，分页对象就有总页数等信息
        // from userinfo up1_0 limit ?,?   框架的基础就没有必须要使用limit了。
//        Page<UserPO> all = userMapper.findAll(PageRequest.of(0, 10));
//        System.out.println(all.getContent());
//        System.out.println("总页数:"+all.getTotalPages());
//        System.out.println("总数据量:"+all.getTotalElements());
//        System.out.println("Pageable对象:"+all.getPageable());

        //4.动态sql
//        UserPO userPO = new UserPO(); //动态sql 前端传过来的对象
//        userPO.setEmail("23@");
//        ExampleMatcher exampleMatcher = ExampleMatcher.matching().withIgnoreNullValues() //忽略null值（null不参与搜索）
//                .withMatcher("email", ExampleMatcher.GenericPropertyMatcher::contains)
//                .withMatcher("username", ExampleMatcher.GenericPropertyMatcher::contains); // contains就是like的 %?% 包含
//        List<UserPO> all = userMapper.findAll(Example.of(userPO, exampleMatcher));
//        System.out.println(all);
        //5.包含排序，分页，动态sql 完整的示例
        UserPO userPO = new UserPO(); //动态sql 前端传过来的对象
        userPO.setEmail("23@");
        ExampleMatcher exampleMatcher = ExampleMatcher.matching().withIgnoreNullValues() //忽略null值（null不参与搜索）
                .withMatcher("email", ExampleMatcher.GenericPropertyMatcher::contains)
                .withMatcher("username", ExampleMatcher.GenericPropertyMatcher::contains); // contains就是like的 %?% 包含
        //分页
        //排序：
        PageRequest pageRequest = PageRequest.of(0,10,Sort.by(Sort.Direction.DESC,"id"));
        Page<UserPO> all = userMapper.findAll(Example.of(userPO, exampleMatcher), pageRequest);
        //完全实现一个 包含所有能力的一个分页查询。
//        Page对象是可以直接返回给前端的，额外外部再封装一层 ResponseEntity。
    }
}
