package com.woniuxy.mapper;

import com.woniuxy.entity.UserPO;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

//Jpa<实体类的名字，主键id的类型>，这个就是约定
public interface UserMapper extends JpaRepository<UserPO,Long> {
    UserPO findOneByUsernameAndPassword(String root, String number);


    List<UserPO> findAllByOrderByUsernameDesc();

    Optional<UserPO> findOneByEmail(String email);

    Optional<UserPO> findOneByUsernameOrEmail(String username, String email);
}
