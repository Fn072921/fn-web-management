package org.example.tliaswebmanagement;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.example.tliaswebmanagement.mapper.EmpMapper;
import org.example.tliaswebmanagement.pojo.Emp;
import org.example.tliaswebmanagement.pojo.EmpQueryParam;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootTest
class TliasWebManagementApplicationTests {

    @Autowired
    private EmpMapper empMapper;

    @Test
    public void testList(EmpQueryParam empQueryParam) {
        List<Emp> empList = empMapper.list(empQueryParam);
        empList.forEach(System.out::println);
    }

    @Test
    public void testGenJwt() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 10);
        claims.put("username", "fn");

        // 直接生成一个适用于 HS256 的密钥
        Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

        //生成JWT令牌时，需要指定生成令牌签名时签名算法是什么以及密钥是什么
        String jwt = Jwts.builder().signWith(SignatureAlgorithm.HS256, key)
                //添加自定义数据，该函数的形参要求是Map
                .addClaims(claims)
                // 设置令牌过期时间
                .setExpiration(new Date(System.currentTimeMillis() + 12 * 3600 * 1000))
                .compact(); //构建令牌

        System.out.println(jwt);

        Claims claims1 = Jwts.parser()
                .setSigningKey(key)       // 传入你的 Key 对象
                .build()
                .parseClaimsJws(jwt)      // 解析 JWS (带签名的 JWT)
                .getBody();               // 获取 Payload (Claims)

        System.out.println(claims1);

    }

}
