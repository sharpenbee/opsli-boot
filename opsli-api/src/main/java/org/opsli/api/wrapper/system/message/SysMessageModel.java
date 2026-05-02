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
 * 个人消息
 *
 * @author OPSLI
 * @date 2026-05-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SysMessageModel extends ApiWrapper {

    /**
     * 接收用户ID
     */
    @Schema(description = "接收用户ID")
    @ExcelProperty(value = "接收用户ID", order = 1)
    @ExcelInfo
    @Validator({ValidatorType.IS_NOT_NULL, ValidatorType.IS_INTEGER})
    @ValidatorLenMax(19)
    private Long userId;

    /**
     * 消息标题
     */
    @Schema(description = "消息标题")
    @ExcelProperty(value = "消息标题", order = 2)
    @ExcelInfo
    @Validator({ValidatorType.IS_NOT_NULL})
    @ValidatorLenMax(200)
    private String title;

    /**
     * 消息内容
     */
    @Schema(description = "消息内容")
    @ExcelProperty(value = "消息内容", order = 3)
    @ExcelInfo
    private String content;

    /**
     * 是否已读：0未读 1已读
     */
    @Schema(description = "是否已读：0未读 1已读")
    @ExcelProperty(value = "是否已读", order = 4)
    @ExcelInfo
    @ValidatorLenMax(1)
    private String isRead;

    /**
     * 阅读时间
     */
    @Schema(description = "阅读时间")
    @ExcelProperty(value = "阅读时间", order = 5)
    @ExcelInfo
    private Date readTime;

    /**
     * 发送时间
     */
    @Schema(description = "发送时间")
    @ExcelProperty(value = "发送时间", order = 6)
    @ExcelInfo
    @Validator({ValidatorType.IS_NOT_NULL})
    private Date sendTime;

    /**
     * 消息类型：1系统消息 2通知消息
     */
    @Schema(description = "消息类型：1系统消息 2通知消息")
    @ExcelProperty(value = "消息类型", order = 7)
    @ExcelInfo
    @ValidatorLenMax(1)
    private String msgType;

    /**
     * 多租户ID
     */
    @Schema(description = "多租户ID")
    @ExcelProperty(value = "多租户ID", order = 8)
    @ExcelInfo
    @ValidatorLenMax(19)
    private Long tenantId;

}
