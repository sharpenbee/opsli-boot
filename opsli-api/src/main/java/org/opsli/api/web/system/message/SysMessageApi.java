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
package org.opsli.api.web.system.message;

import org.opsli.api.base.result.ResultWrapper;
import org.opsli.api.wrapper.system.message.SysMessageModel;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 个人消息 API
 *
 * @author OPSLI
 * @date 2026-05-02
 */
public interface SysMessageApi {

    /** 标题 */
    String TITLE = "个人消息";
    /** 子标题 */
    String SUB_TITLE = "消息";

    /**
     * 消息 查一条
     * @param model 模型
     * @return ResultWrapper
     */
    @GetMapping("/get")
    ResultWrapper<SysMessageModel> get(SysMessageModel model);

    /**
     * 消息 查询分页
     * @param pageNo 当前页
     * @param pageSize 每页条数
     * @param request request
     * @return ResultWrapper
     */
    @GetMapping("/findPage")
    ResultWrapper<?> findPage(
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest request
    );

    /**
     * 消息 新增
     * @param model 模型
     * @return ResultWrapper
     */
    @PostMapping("/insert")
    ResultWrapper<?> insert(@RequestBody SysMessageModel model);

    /**
     * 消息 修改
     * @param model 模型
     * @return ResultWrapper
     */
    @PostMapping("/update")
    ResultWrapper<?> update(@RequestBody SysMessageModel model);

    /**
     * 消息 删除
     * @param id ID
     * @return ResultWrapper
     */
    @PostMapping("/del")
    ResultWrapper<?> del(String id);

    /**
     * 消息 批量删除
     * @param ids ID 数组
     * @return ResultWrapper
     */
    @PostMapping("/delAll")
    ResultWrapper<?> delAll(String ids);

    /**
     * 标记消息为已读
     * @param id 消息ID
     * @return ResultWrapper
     */
    @PostMapping("/markAsRead")
    ResultWrapper<?> markAsRead(String id);

    /**
     * 获取当前用户未读消息数量
     * @return ResultWrapper
     */
    @GetMapping("/countUnread")
    ResultWrapper<Integer> countUnread();

    /**
     * 获取当前用户消息列表
     * @param isRead 是否已读（null表示查询全部）
     * @return ResultWrapper
     */
    @GetMapping("/getMyMessages")
    ResultWrapper<List<SysMessageModel>> getMyMessages(@RequestParam(name = "isRead", required = false) String isRead);

    /**
     * 消息 Excel 导出认证
     *
     * @param type 类型
     * @param request request
     */
    @GetMapping("/excel/auth/{type}")
    ResultWrapper<String> exportExcelAuth(
            @PathVariable("type") String type,
            HttpServletRequest request);

    /**
     * 消息 Excel 导出
     *
     * @param certificate 凭证
     * @param response response
     */
    @GetMapping("/excel/export/{certificate}")
    void exportExcel(
            @PathVariable("certificate") String certificate,
            HttpServletResponse response);

    /**
     * 消息 Excel 导入
     * @param request 文件流 request
     * @return ResultWrapper
     */
    @PostMapping("/importExcel")
    ResultWrapper<?> importExcel(MultipartHttpServletRequest request);

}
