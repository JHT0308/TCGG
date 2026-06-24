package org.example.code20232122035;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("org.example.code20232122035.mapper")
public class Code20232122035Application {
	public static void main(String[] args) {
		SpringApplication.run(Code20232122035Application.class, args);
	}
}