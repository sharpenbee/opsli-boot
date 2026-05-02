/**
 * Copyright 2020 OPSLI 快速开发平台 https://www.opsli.com
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package org.opsli.api.wrapper.system.message;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.opsli.api.base.warpper.ApiWrapper;
import org.opsli.common.annotation.validator.Validator;
import org.opsli.common.annotation.validator.ValidatorLenMax;
import org.opsli.common.enums.ValidatorType;
import org.opsli.plugins.excel.annotation.ExcelInfo;

import java.util.Date;

/**
 * 系统公告
 *
 * @author OPSLI
 * @date 2026-05-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SysAnnouncementModel extends ApiWrapper {

    /**
     * 公告标题
     */
    @Schema(description = "公告标题")
    @ExcelProperty(value = "公告标题", order = 1)
    @ExcelInfo
    @Validator({ValidatorType.IS_NOT_NULL})
    @ValidatorLenMax(200)
    private String title;

    /**
     * 公告内容
     */
    @Schema(description = "公告内容")
    @ExcelProperty(value = "公告内容", order = 2)
    @ExcelInfo
    private String content;

    /**
     * 发布时间
     */
    @Schema(description = "发布时间")
    @ExcelProperty(value = "发布时间", order = 3)
    @ExcelInfo
    private Date publishTime;

    /**
     * 过期时间
     */
    @Schema(description = "过期时间")
    @ExcelProperty(value = "过期时间", order = 4)
    @ExcelInfo
    private Date expireTime;

    /**
     * 状态：0草稿 1已发布
     */
    @Schema(description = "状态：0草稿 1已发布")
    @ExcelProperty(value = "状态", order = 5)
    @ExcelInfo
    @ValidatorLenMax(1)
    private String status;

    /**
     * 发布人ID
     */
    @Schema(description = "发布人ID")
    @ExcelProperty(value = "发布人ID", order = 6)
    @ExcelInfo
    @ValidatorLenMax(19)
    private Long publishBy;

    /**
     * 多租户ID
     */
    @Schema(description = "多租户ID")
    @ExcelProperty(value = "多租户ID", order = 7)
    @ExcelInfo
    @ValidatorLenMax(19)
    private Long tenantId;

}
