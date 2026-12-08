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
	void versionComesFromTheBuild() {
		// build-info runs during the Maven build, so tests see the ${revision} version.
		assertThat(controller.version()).containsEntry("version", "0.0.0-SNAPSHOT");
	}

}
