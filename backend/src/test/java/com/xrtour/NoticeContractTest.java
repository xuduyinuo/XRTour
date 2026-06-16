package com.xrtour;

import com.xrtour.entity.Notice;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NoticeContractTest {
    @Test
    void noticeStoresTickerFields() {
        Notice notice = new Notice();
        notice.setTitle("平台通知");
        notice.setContent("文旅资源持续更新中");
        notice.setSort(10);
        notice.setStatus(1);

        assertThat(notice.getTitle()).isEqualTo("平台通知");
        assertThat(notice.getContent()).contains("文旅资源");
        assertThat(notice.getSort()).isEqualTo(10);
        assertThat(notice.getStatus()).isEqualTo(1);
    }
}
