package io.d4rkr0n1n.sample;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SampleApplicationTests {

	@Autowired
	private SampleController controller;

	@Test
	void contextLoads() {
	}

	@Test
	void versionComesFromTheBuild(
			@Autowired org.springframework.boot.info.BuildProperties buildProperties) {
		assertThat(controller.version()).containsEntry("version", buildProperties.getVersion());
	}

}
