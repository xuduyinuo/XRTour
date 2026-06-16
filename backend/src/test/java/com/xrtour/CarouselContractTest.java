package com.xrtour;

import com.xrtour.entity.Carousel;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CarouselContractTest {
    @Test
    void carouselStoresDisplayAndNavigationFields() {
        Carousel carousel = new Carousel();
        carousel.setTitle("首页轮播");
        carousel.setImageUrl("https://example.com/banner.jpg");
        carousel.setLinkType("RESOURCE");
        carousel.setLinkId(3001L);
        carousel.setSort(10);
        carousel.setStatus(1);

        assertThat(carousel.getTitle()).isEqualTo("首页轮播");
        assertThat(carousel.getImageUrl()).endsWith("banner.jpg");
        assertThat(carousel.getLinkType()).isEqualTo("RESOURCE");
        assertThat(carousel.getLinkId()).isEqualTo(3001L);
        assertThat(carousel.getSort()).isEqualTo(10);
        assertThat(carousel.getStatus()).isEqualTo(1);
    }
}
