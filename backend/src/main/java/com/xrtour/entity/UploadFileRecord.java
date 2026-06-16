package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_upload_file")
public class UploadFileRecord extends BaseEntity {
    private String url;
    private String objectKey;
    private String status;
}
