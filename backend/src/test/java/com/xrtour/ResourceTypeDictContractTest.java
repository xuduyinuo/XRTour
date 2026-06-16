package com.xrtour;

import com.xrtour.entity.ResourceTypeDict;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResourceTypeDictContractTest {
    @Test
    void resourceTypeStoresCodeAndDisplayName() {
        ResourceTypeDict type = new ResourceTypeDict();
        type.setName("景点");
        type.setCode("SCENIC_SPOT");
        type.setSort(10);
        type.setStatus(1);

        assertThat(type.getName()).isEqualTo("景点");
        assertThat(type.getCode()).isEqualTo("SCENIC_SPOT");
        assertThat(type.getSort()).isEqualTo(10);
        assertThat(type.getStatus()).isEqualTo(1);
    }
}
