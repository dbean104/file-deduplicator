package com.dbean104.filededuplicator;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class ChecksumCalculatorTest {

    @Test
    void test() {
        // given
        final ChecksumCalculator checksumCalculator = new ChecksumCalculator();
        final byte[] fileBytes = """
                This is the water, and this is the well.
                Drink full, and descend.
                The horse is the white of the eyes, and dark within.""".getBytes(StandardCharsets.UTF_8);

        // when
        final String checksum = checksumCalculator.checksum(fileBytes);

        // then
        assertThat(checksum).isNotNull().hasSizeGreaterThan(1);
    }
}
