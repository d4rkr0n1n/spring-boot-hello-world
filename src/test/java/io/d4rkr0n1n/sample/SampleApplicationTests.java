package io.d4rkr0n1n.sample;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SampleApplicationTests {

	@Autowired
	private SampleController controller;

	@Autowired
	private BuildProperties buildProperties;

	@Test
	void contextLoads() {
	}

	@Test
	void versionComesFromTheBuild() {
		// Compared with the build's own metadata, so it passes with any -Drevision.
		assertThat(controller.version()).containsEntry("version", buildProperties.getVersion());
	}

}
