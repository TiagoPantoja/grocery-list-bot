package com.example.demo

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.TestPropertySource

@SpringBootTest
@TestPropertySource(properties = [
	"telegram.bot.token=123456:fake-token",
	"telegram.bot.username=fake_bot"
])
class ApiApplicationTests {

	@Test
	fun contextLoads() {
	}
}